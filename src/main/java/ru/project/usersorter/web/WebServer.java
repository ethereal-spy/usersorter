package ru.project.usersorter.web;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Встроенный HTTP-сервер на {@link HttpServer} из JDK.
 *
 * <p>Обслуживает один GET-маршрут {@code /} и POST-маршруты
 * {@code /load/manual}, {@code /load/random}, {@code /load/file},
 * {@code /sort}, {@code /save}, {@code /count}. После успешного POST
 * отвечает редиректом 303 на {@code /} (Post/Redirect/Get).
 * Ошибки {@link IllegalArgumentException} возвращаются с кодом 400,
 * {@link IOException} — с кодом 500.</p>
 */
public final class WebServer implements AutoCloseable {

    private static final int MAX_BODY_BYTES = 64 * 1024;
    private static final Set<String> POST_ROUTES = Set.of(
            "/load/manual", "/load/random", "/load/file", "/sort", "/save", "/count");

    private final HttpServer server;
    private final ExecutorService executor;
    private final WebService service;
    private final AtomicBoolean stopped = new AtomicBoolean();

    /**
     * Создаёт сервер на указанном порту.
     *
     * @param port    порт; {@code 0} означает выбрать свободный порт автоматически
     * @param dataDir папка для чтения и записи файлов
     * @throws IOException если не удалось открыть порт
     */
    public WebServer(int port, Path dataDir) throws IOException {
        this.service = new WebService(dataDir);
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.executor = Executors.newFixedThreadPool(4, runnable -> {
            Thread thread = new Thread(runnable, "usersorter-web");
            thread.setDaemon(true);
            return thread;
        });
        this.server.setExecutor(executor);
        this.server.createContext("/", this::handle);
    }

    /**
     * Запускает обработку запросов.
     */
    public void start() {
        server.start();
    }

    /**
     * Возвращает фактический порт сервера (полезно при создании с портом {@code 0}).
     *
     * @return номер порта
     */
    public int port() {
        return server.getAddress().getPort();
    }

    /**
     * Останавливает сервер и освобождает потоки обработки запросов.
     */
    public void stop() {
        if (stopped.compareAndSet(false, true)) {
            server.stop(0);
            executor.shutdownNow();
        }
    }

    @Override
    public void close() {
        stop();
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            dispatch(exchange);
        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, message(e), null);
        } catch (IOException e) {
            sendError(exchange, 500, message(e), null);
        } catch (RuntimeException e) {
            System.err.println("Ошибка веб-сервера: " + e);
            sendError(exchange, 500, "Внутренняя ошибка сервера.", null);
        } finally {
            exchange.close();
        }
    }

    private void dispatch(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if ("/".equals(path)) {
            if (!"GET".equals(method)) {
                sendError(exchange, 405, "Метод не поддерживается.", "GET");
                return;
            }
            sendHtml(exchange, 200, PageRenderer.render(service.snapshotForGet(), null));
            return;
        }

        if (POST_ROUTES.contains(path)) {
            if (!"POST".equals(method)) {
                sendError(exchange, 405, "Метод не поддерживается.", "POST");
                return;
            }
            handlePost(exchange, path);
            return;
        }

        sendError(exchange, 404, "Страница не найдена.", null);
    }

    private void handlePost(HttpExchange exchange, String path) throws IOException {
        String body = new String(readBody(exchange), StandardCharsets.UTF_8);
        Map<String, List<String>> form = parseFormValues(body);
        switch (path) {
            case "/load/manual" -> service.loadManual(first(form, "size"), values(form, "id"),
                    values(form, "name"), values(form, "email"));
            case "/load/random" -> service.loadRandom(first(form, "size"));
            case "/load/file" -> service.loadFile(first(form, "file"), first(form, "size"));
            case "/sort" -> service.sort(first(form, "field"), first(form, "algorithm"), first(form, "mode"));
            case "/save" -> service.save(first(form, "filename"));
            case "/count" -> service.count(first(form, "id"), first(form, "name"),
                    first(form, "email"), first(form, "threads"));
            default -> throw new IllegalArgumentException("Неизвестный маршрут.");
        }
        exchange.getResponseHeaders().set("Location", "/");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(303, -1);
    }

    private static byte[] readBody(HttpExchange exchange) throws IOException {
        byte[] bytes = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
        if (bytes.length > MAX_BODY_BYTES) {
            throw new IllegalArgumentException("Слишком большой запрос.");
        }
        return bytes;
    }

    static Map<String, String> parseForm(String body) {
        Map<String, String> result = new LinkedHashMap<>();
        parseFormValues(body).forEach((key, values) -> result.put(key, values.get(0)));
        return result;
    }

    static Map<String, List<String>> parseFormValues(String body) {
        Map<String, List<String>> result = new LinkedHashMap<>();
        if (body == null || body.isEmpty()) {
            return result;
        }
        for (String pair : body.split("&", -1)) {
            if (pair.isEmpty()) {
                continue;
            }
            int separator = pair.indexOf('=');
            String rawKey = separator >= 0 ? pair.substring(0, separator) : pair;
            String rawValue = separator >= 0 ? pair.substring(separator + 1) : "";
            String key;
            String value;
            try {
                key = URLDecoder.decode(rawKey, StandardCharsets.UTF_8);
                value = URLDecoder.decode(rawValue, StandardCharsets.UTF_8);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Некорректные данные формы.", e);
            }
            result.computeIfAbsent(key, ignored -> new ArrayList<>()).add(value);
        }
        return result;
    }

    private static String first(Map<String, List<String>> form, String key) {
        List<String> values = form.get(key);
        return values == null || values.isEmpty() ? null : values.get(0);
    }

    private static List<String> values(Map<String, List<String>> form, String key) {
        List<String> values = form.get(key);
        return values == null ? List.of() : values;
    }

    private void sendError(HttpExchange exchange, int status, String message, String allow) throws IOException {
        if (allow != null) {
            exchange.getResponseHeaders().set("Allow", allow);
        }
        sendHtml(exchange, status, PageRenderer.render(service.snapshotForError(), message));
    }

    private static void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "text/html; charset=UTF-8");
        headers.set("Cache-Control", "no-store");
        headers.set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    private static String message(Throwable error) {
        String message = error.getMessage();
        return message == null || message.isBlank() ? error.getClass().getSimpleName() : message;
    }
}
