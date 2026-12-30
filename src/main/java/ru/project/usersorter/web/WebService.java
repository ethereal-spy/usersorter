package ru.project.usersorter.web;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.io.FileUserDataSource;
import ru.project.usersorter.io.RandomUserDataSource;
import ru.project.usersorter.model.User;
import ru.project.usersorter.model.UserField;
import ru.project.usersorter.service.MenuActions;
import ru.project.usersorter.sort.BubbleSort;
import ru.project.usersorter.sort.InsertionSort;
import ru.project.usersorter.sort.SelectionSort;
import ru.project.usersorter.sort.SortStrategy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Состояние веб-приложения и операции над ним.
 *
 * <p>Коллекция и последняя сортировка хранятся в памяти. Все методы,
 * читающие или изменяющие состояние, синхронизированы, потому что
 * {@link CustomList} не потокобезопасна.</p>
 */
public class WebService {

    private static final AlgorithmDef BUBBLE =
            new AlgorithmDef("BUBBLE", "Пузырьковая", "Пузырьковая сортировка", new BubbleSort<>());
    private static final AlgorithmDef INSERTION =
            new AlgorithmDef("INSERTION", "Вставками", "Сортировка вставками", new InsertionSort<>());
    private static final AlgorithmDef SELECTION =
            new AlgorithmDef("SELECTION", "Выбором", "Сортировка выбором", new SelectionSort<>());
    private static final Map<String, AlgorithmDef> ALGORITHMS = createAlgorithms();

    private final Path dataDir;
    private final MenuActions actions;
    private CustomList<User> users = new CustomList<>();
    private SortState lastSort;
    private CountSummary lastCount;
    private Flash flash;
    private String activeLoadTab = "manual";
    private ManualDraft manualDraft;

    public WebService(Path dataDir) {
        this(dataDir, new MenuActions());
    }

    WebService(Path dataDir, MenuActions actions) {
        if (dataDir == null) {
            throw new IllegalArgumentException("Не задана папка для файлов data/");
        }
        if (actions == null) {
            throw new IllegalArgumentException("Не заданы действия приложения");
        }
        this.dataDir = dataDir.toAbsolutePath().normalize();
        this.actions = actions;
    }

    public synchronized void loadManual(String rawSize, List<String> rawIds, List<String> rawNames,
                                        List<String> rawEmails) {
        activeLoadTab = "manual";
        List<String> ids = rawIds == null ? List.of() : rawIds;
        List<String> names = rawNames == null ? List.of() : rawNames;
        List<String> emails = rawEmails == null ? List.of() : rawEmails;
        manualDraft = createDraft(rawSize, ids, names, emails);
        int size = parsePositive(rawSize, "Количество пользователей");
        if (ids.size() != size || names.size() != size || emails.size() != size) {
            throw new IllegalArgumentException("Количество строк с пользователями не совпадает "
                    + "с полем «Количество пользователей» (" + size + ").");
        }
        CustomList<User> loaded = new CustomList<>();
        User last = null;
        for (int i = 0; i < size; i++) {
            try {
                int id = parseInt(ids.get(i), "ID");
                User user = new User.Builder()
                        .id(id)
                        .name(strip(names.get(i)))
                        .email(strip(emails.get(i)))
                        .build();
                loaded.add(user);
                last = user;
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Пользователь " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        String details = size == 1
                ? "Пользователь: " + last
                : "Вручную: " + size + " " + usersWord(size);
        replaceUsers(loaded, new Flash("Коллекция загружена.", details));
    }

    public synchronized void loadRandom(String rawSize) throws IOException {
        activeLoadTab = "random";
        int size = parsePositive(rawSize, "Количество пользователей");
        CustomList<User> loaded = actions.load(new RandomUserDataSource(), size);
        replaceUsers(loaded, new Flash("Коллекция загружена.",
                "Случайные пользователи: " + size + " " + usersWord(size)));
    }

    public synchronized void loadFile(String fileName, String rawSize) throws IOException {
        activeLoadTab = "file";
        int size = parsePositive(rawSize, "Количество пользователей");
        Path file = resolveDataFile(fileName);
        CustomList<User> loaded;
        try {
            loaded = actions.load(new FileUserDataSource(file), size);
        } catch (IOException e) {
            throw sanitize(e);
        }
        replaceUsers(loaded, new Flash("Коллекция загружена.",
                "Файл data/" + displayPath(file) + " · " + size + " " + usersWord(size)));
    }

    public synchronized void sort(String rawField, String rawAlgorithm, String rawMode) {
        requireUsers();
        UserField field = parseField(rawField);
        AlgorithmDef algorithm = parseAlgorithm(rawAlgorithm);
        boolean even = parseMode(rawMode);
        actions.sort(users, field, algorithm.strategy(), even);
        lastSort = new SortState(algorithm, field, even);
        String modeLabel = even ? "Чёт-нечёт" : "Обычная";
        flash = new Flash("Коллекция отсортирована.",
                algorithm.label() + " · поле " + field.name() + " · режим «" + modeLabel + "»");
    }

    public synchronized void save(String fileName) throws IOException {
        requireUsers();
        if (lastSort == null) {
            throw new IllegalArgumentException("Сначала отсортируйте коллекцию.");
        }
        Path file = resolveDataFile(fileName);
        try {
            actions.append(file, users, lastSort.algorithm().name(), lastSort.field().name(),
                    lastSort.even() ? "EVEN" : "NORMAL");
        } catch (IOException e) {
            throw sanitize(e);
        }
        flash = new Flash("Результат записан в файл.",
                "data/" + displayPath(file) + " · " + users.size() + " " + usersWord(users.size()));
    }

    public synchronized void count(String rawId, String rawName, String rawEmail, String rawThreads) {
        requireUsers();
        int id = parseInt(rawId, "ID");
        User target = new User.Builder()
                .id(id)
                .name(strip(rawName))
                .email(strip(rawEmail))
                .build();
        int threads = parsePositive(rawThreads, "Количество потоков");
        long total = actions.count(users, target, threads);
        lastCount = new CountSummary(target, total, threads);
        flash = new Flash("Подсчёт выполнен.",
                "Пользователь " + target + " встречается " + total + " раз(а)");
    }

    public synchronized Snapshot snapshotForGet() {
        return snapshot(true);
    }

    public synchronized Snapshot snapshotForError() {
        return snapshot(false);
    }

    Path resolveDataFile(String rawName) {
        String name = strip(rawName);
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Укажите имя файла в папке data/.");
        }
        Path relative;
        try {
            relative = Path.of(name);
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("Недопустимый путь к файлу: " + name, e);
        }
        if (relative.isAbsolute() || relative.getRoot() != null) {
            throw new IllegalArgumentException("Укажите имя файла внутри папки data/, без абсолютного пути.");
        }
        Path base = dataDir.toAbsolutePath().normalize();
        Path candidate = base.resolve(relative).normalize();
        if (!candidate.startsWith(base) || candidate.equals(base)) {
            throw new IllegalArgumentException("Файл должен находиться внутри папки data/.");
        }
        return candidate;
    }

    private Snapshot snapshot(boolean consumeFlash) {
        List<User> copy = new ArrayList<>(users.size());
        for (User user : users) {
            copy.add(user);
        }
        SortSummary sort = null;
        if (lastSort != null) {
            sort = new SortSummary(
                    lastSort.algorithm().key(),
                    lastSort.algorithm().name(),
                    lastSort.field().name(),
                    lastSort.even() ? "EVEN" : "NORMAL");
        }
        Flash currentFlash = flash;
        if (consumeFlash) {
            flash = null;
        }
        return new Snapshot(List.copyOf(copy), sort, listDataFiles(), lastCount, currentFlash,
                activeLoadTab, manualDraft);
    }

    /**
     * Убирает из сообщения об ошибке абсолютный путь к папке data,
     * чтобы он не попадал на страницу.
     */
    private IOException sanitize(IOException error) {
        String message = error.getMessage();
        if (message == null || message.isEmpty()) {
            return error;
        }
        String base = dataDir.toString();
        if (!message.contains(base)) {
            return error;
        }
        String safe = message.replace(base, "data").replace('\\', '/');
        return new IOException(safe, error);
    }

    private List<String> listDataFiles() {
        if (!Files.isDirectory(dataDir)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(dataDir)) {
            return stream.filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .sorted()
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    private void replaceUsers(CustomList<User> loaded, Flash newFlash) {
        users = loaded;
        lastSort = null;
        lastCount = null;
        flash = newFlash;
        manualDraft = null;
    }

    private static ManualDraft createDraft(String rawSize, List<String> ids, List<String> names,
                                           List<String> emails) {
        int count = Math.max(ids.size(), Math.max(names.size(), emails.size()));
        List<ManualRow> rows = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            rows.add(new ManualRow(valueAt(ids, i), valueAt(names, i), valueAt(emails, i)));
        }
        return new ManualDraft(rawSize, rows);
    }

    private static String valueAt(List<String> values, int index) {
        return index < values.size() ? values.get(index) : "";
    }

    private void requireUsers() {
        if (users == null || users.isEmpty()) {
            throw new IllegalArgumentException("Сначала загрузите пользователей.");
        }
    }

    private String displayPath(Path file) {
        return dataDir.toAbsolutePath().normalize().relativize(file).toString().replace('\\', '/');
    }

    private static int parseInt(String raw, String label) {
        String value = strip(raw);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Не указано поле «" + label + "».");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Поле «" + label + "» должно быть целым числом.", e);
        }
    }

    private static int parsePositive(String raw, String label) {
        int value = parseInt(raw, label);
        if (value < 1) {
            throw new IllegalArgumentException("Поле «" + label + "» должно быть не меньше 1.");
        }
        return value;
    }

    private static UserField parseField(String raw) {
        String value = strip(raw).toUpperCase(Locale.ROOT);
        try {
            return UserField.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестное поле сортировки.", e);
        }
    }

    private static AlgorithmDef parseAlgorithm(String raw) {
        AlgorithmDef algorithm = ALGORITHMS.get(strip(raw).toUpperCase(Locale.ROOT));
        if (algorithm == null) {
            throw new IllegalArgumentException("Неизвестный алгоритм сортировки.");
        }
        return algorithm;
    }

    private static boolean parseMode(String raw) {
        return switch (strip(raw).toLowerCase(Locale.ROOT)) {
            case "normal" -> false;
            case "even" -> true;
            default -> throw new IllegalArgumentException("Неизвестный режим сортировки.");
        };
    }

    private static String strip(String value) {
        return value == null ? "" : value.strip();
    }

    static String usersWord(int count) {
        int mod100 = Math.abs(count) % 100;
        int mod10 = mod100 % 10;
        if (mod100 >= 11 && mod100 <= 14) {
            return "пользователей";
        }
        if (mod10 == 1) {
            return "пользователь";
        }
        if (mod10 >= 2 && mod10 <= 4) {
            return "пользователя";
        }
        return "пользователей";
    }

    private static Map<String, AlgorithmDef> createAlgorithms() {
        Map<String, AlgorithmDef> map = new LinkedHashMap<>();
        for (AlgorithmDef definition : List.of(BUBBLE, INSERTION, SELECTION)) {
            map.put(definition.key(), definition);
        }
        return Map.copyOf(map);
    }

    private record AlgorithmDef(String key, String name, String label, SortStrategy<User> strategy) {
    }

    private record SortState(AlgorithmDef algorithm, UserField field, boolean even) {
    }

    public record Flash(String title, String details) {
    }

    public record SortSummary(String algorithmKey, String algorithm, String field, String mode) {
    }

    public record CountSummary(User target, long total, int threads) {
    }

    public record ManualRow(String id, String name, String email) {
    }

    public record ManualDraft(String size, List<ManualRow> rows) {
        public ManualDraft {
            rows = List.copyOf(rows);
        }
    }

    public record Snapshot(
            List<User> users,
            SortSummary sort,
            List<String> files,
            CountSummary count,
            Flash flash,
            String activeTab,
            ManualDraft manualDraft) {
    }
}
