package ru.project.usersorter.ui;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.io.FileUserDataSource;
import ru.project.usersorter.io.ManualUserDataSource;
import ru.project.usersorter.io.RandomUserDataSource;
import ru.project.usersorter.io.UserDataSource;
import ru.project.usersorter.model.User;
import ru.project.usersorter.model.UserField;
import ru.project.usersorter.service.MenuActions;
import ru.project.usersorter.sort.SortStrategy;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Scanner;
import java.util.concurrent.CancellationException;

/**
 * Консольное меню для загрузки, просмотра и сортировки пользователей,
 * записи результатов в файл и подсчёта вхождений.
 */
public class ConsoleMenu {

    private static final String MENU = """
            1. Ввести пользователей вручную
            2. Сгенерировать случайно
            3. Загрузить из файла
            4. Показать коллекцию
            5. Отсортировать
            6. Записать результат в файл
            7. Посчитать вхождения в нескольких потоках
            0. Выход""";

    private final Scanner scanner;
    private final PrintStream out;
    private final List<Algorithm> algorithms;
    private final MenuActions actions;
    private final ManualUserDataSource manual;
    private CustomList<User> users;
    private SortInfo lastSort;

    private record Algorithm(String name, SortStrategy<User> strategy) {}
    private record SortInfo(String algorithm, String field, String mode) {}

    /**
     * Создаёт меню без подключённых алгоритмов сортировки.
     *
     * @param scanner сканер для чтения команд и данных пользователей
     * @param out поток для вывода меню, результатов и сообщений об ошибках
     */
    public ConsoleMenu(Scanner scanner, PrintStream out) {
        this(scanner, out, Map.of());
    }

    /**
     * Создаёт меню с доступными алгоритмами сортировки.
     *
     * @param scanner общий сканер команд и данных пользователей
     * @param out поток для вывода меню и результатов
     * @param algorithms названия и стратегии в порядке показа в меню
     */
    public ConsoleMenu(Scanner scanner, PrintStream out, Map<String, SortStrategy<User>> algorithms) {
        this(scanner, out, algorithms, new MenuActions());
    }

    ConsoleMenu(Scanner scanner, PrintStream out, Map<String, SortStrategy<User>> algorithms,
                MenuActions actions) {
        this.scanner = Objects.requireNonNull(scanner);
        this.out = Objects.requireNonNull(out);
        this.actions = Objects.requireNonNull(actions);
        this.manual = new ManualUserDataSource(scanner, out::println);
        this.algorithms = algorithms.entrySet().stream()
                .map(entry -> new Algorithm(entry.getKey(), entry.getValue()))
                .toList();
    }

    /**
     * Обрабатывает команды до выбора пункта {@code 0} (выход).
     */
    public void run() {
        while (true) {
            out.println(MENU);
            try {
                int command = readNumber("Выберите пункт меню", 0, 7);
                switch (command) {
                    case 0 -> { return; }
                    case 1 -> load(manual);
                    case 2 -> load(new RandomUserDataSource());
                    case 3 -> load(new FileUserDataSource(readPath("Путь к файлу с пользователями")));
                    case 4 -> showUsers();
                    case 5 -> sort();
                    case 6 -> save();
                    case 7 -> count();
                }
            } catch (NoSuchElementException e) {
                return;
            } catch (CancellationException e) {
                out.println(e.getMessage());
            } catch (UnsupportedOperationException e) {
                out.println("Этот модуль пока не подключён.");
            } catch (IOException | IllegalArgumentException | IllegalStateException e) {
                out.println("Ошибка. " + e.getMessage());
            }
        }
    }

    private void load(UserDataSource source) throws IOException {
        int size = readNumber("Количество пользователей", 1, Integer.MAX_VALUE);
        users = actions.load(source, size);
        lastSort = null;
        out.println("Размер коллекции — " + users.size());
    }

    private void requireUsers() {
        if (users == null || users.isEmpty()) {
            throw new IllegalStateException("Сначала загрузите пользователей в пунктах 1–3.");
        }
    }

    private void showUsers() {
        requireUsers();
        for (User user : users) {
            out.println(user);
        }
    }

    private void sort() {
        requireUsers();
        if (algorithms.isEmpty()) {
            out.println("Алгоритмы сортировки пока не подключены.");
            return;
        }
        out.println("1. ID   2. Имя   3. Email");
        UserField field = switch (readNumber("Поле сортировки", 1, 3)) {
            case 1 -> UserField.ID;
            case 2 -> UserField.NAME;
            default -> UserField.EMAIL;
        };
        for (int i = 0; i < algorithms.size(); i++) {
            out.println((i + 1) + ". " + algorithms.get(i).name());
        }
        Algorithm algorithm = algorithms.get(readNumber("Алгоритм", 1, algorithms.size()) - 1);
        out.println("1. Обычная   2. Только пользователи с чётным ID");
        boolean evenOnly = readNumber("Режим сортировки", 1, 2) == 2;
        actions.sort(users, field, algorithm.strategy(), evenOnly);
        lastSort = new SortInfo(algorithm.name(), field.name(), evenOnly ? "EVEN" : "NORMAL");
        showUsers();
    }

    private void save() throws IOException {
        requireUsers();
        if (lastSort == null) {
            out.println("Сначала отсортируйте коллекцию в пункте 5.");
            return;
        }
        Path path = readPath("Путь к файлу для дозаписи");
        actions.append(path, users, lastSort.algorithm(), lastSort.field(), lastSort.mode());
        out.println("Результат записан в файл " + path);
    }

    private void count() throws IOException {
        requireUsers();
        out.println("Введите данные пользователя для подсчёта вхождений.");
        User target = actions.load(manual, 1).get(0);
        int threads = readNumber("Количество потоков", 1, Integer.MAX_VALUE);
        long total = actions.count(users, target, threads);
        out.println("Пользователь " + target + " встречается " + total + " раз(а)");
    }

    private int readNumber(String prompt, int min, int max) {
        while (true) {
            String value = readLine(prompt);
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                out.println("Введите целое число.");
                continue;
            }
            out.println(max == Integer.MAX_VALUE
                    ? "Введите положительное целое число."
                    : "Введите число от " + min + " до " + max + ".");
        }
    }

    private Path readPath(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                if (!value.isEmpty()) {
                    return Path.of(value);
                }
            } catch (InvalidPathException e) {
                out.println("Недопустимый путь к файлу.");
                continue;
            }
            out.println("Путь к файлу не может быть пустым.");
        }
    }

    private String readLine(String prompt) {
        out.println(prompt);
        return scanner.nextLine().strip();
    }
}
