package ru.project.usersorter;

import ru.project.usersorter.web.JUnitTestDashboard;
import ru.project.usersorter.web.WebServer;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Dev-запуск веб-интерфейса с вкладкой «Тесты» для запуска JUnit-тестов.
 *
 * <p>Класс находится в тестовых исходниках и не попадает в обычную сборку
 * приложения: JUnit и тестовые классы доступны только в тестовом classpath.
 * В IntelliJ IDEA достаточно запустить {@code TestDashboardMain.main()}
 * (рабочая папка — корень репозитория). Сервер слушает только {@code 127.0.0.1},
 * в отличие от обычного {@code WebMain}.</p>
 */
public final class TestDashboardMain {

    private static final int DEFAULT_PORT = 8080;

    private TestDashboardMain() {
    }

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
        JUnitTestDashboard dashboard = new JUnitTestDashboard();
        WebServer server = new WebServer(port, dataDir, dashboard);
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop, "usersorter-tests-web-shutdown"));
        System.out.println("User Sorter web (dev-режим с тестами) запущен: http://127.0.0.1:"
                + server.port() + "/?tab=tests");
        System.out.println("Доступен только на 127.0.0.1. Папка для файлов: "
                + dataDir.toAbsolutePath().normalize());
    }
}
