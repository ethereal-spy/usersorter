package ru.project.usersorter;

import ru.project.usersorter.web.WebServer;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Точка входа веб-интерфейса User Sorter.
 *
 * <p>Первый аргумент командной строки — необязательный номер порта
 * (по умолчанию 8080). Файлы читаются и пишутся в папке {@code data/}
 * рядом с рабочим каталогом.</p>
 */
public class WebMain {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) throws IOException {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Порт должен быть целым числом: " + args[0], e);
            }
        }

        Path dataDir = Path.of("data");
        WebServer server = new WebServer(port, dataDir);
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop, "usersorter-web-shutdown"));
        System.out.println("User Sorter web запущен: http://localhost:" + server.port() + "/");
        System.out.println("Папка для файлов: " + dataDir.toAbsolutePath().normalize());
    }
}
