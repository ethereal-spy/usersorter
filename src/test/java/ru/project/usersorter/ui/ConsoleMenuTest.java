package ru.project.usersorter.ui;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.comparator.UserComparators;
import ru.project.usersorter.io.TestUsers;
import ru.project.usersorter.io.UserDataSource;
import ru.project.usersorter.model.User;
import ru.project.usersorter.model.UserField;
import ru.project.usersorter.service.MenuActions;
import ru.project.usersorter.sort.SortStrategy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class ConsoleMenuTest {

    private static final String ANNA = "1\nАнна\nanna@example.org\n";
    private static final String IVAN = "2\nИван\nivan@example.org\n";
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8);
    private final Map<String, SortStrategy<User>> algorithms = new LinkedHashMap<>();
    private final RecordingActions actions = new RecordingActions();

    @TempDir
    Path directory;

    private String run(String input) {
        try (Scanner scanner = new Scanner(input)) {
            new ConsoleMenu(scanner, out, algorithms, actions).run();
            return output.toString(StandardCharsets.UTF_8);
        }
    }

    @Test
    void shouldRejectInvalidCommandsAndStopOnlyOnZero() {
        try (Scanner scanner = new Scanner("q\nx\n8\n0\nnext\n")) {
            new ConsoleMenu(scanner, out).run();
            assertEquals("next", scanner.nextLine());
        }
        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Введите целое число"));
        assertTrue(text.contains("от 0 до 7"));
    }

    @Test
    void shouldStopReadingWhenInputEndsInsideCommand() {
        assertTrue(run("2\n").contains("Количество пользователей"));
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 6, 7})
    void shouldRequestDataBeforeWorkingWithCollection(int command) {
        String text = run(command + "\n0\n");
        assertTrue(text.contains("Сначала загрузите"));
    }

    @Test
    void shouldReadAndDisplayManualInputAfterCorrections() {
        String text = run("1\nx\n0\n1\nbad\n" + ANNA + "4\n0\n");
        assertTrue(text.contains("Введите целое число"));
        assertTrue(text.contains("User{id=1, name='Анна', email='anna@example.org'}"));
    }

    @Test
    void shouldGenerateSelectedNumberOfUsers() {
        String text = run("2\n3\n4\n0\n");
        assertEquals(3, text.lines().filter(line -> line.startsWith("User{")).count());
    }

    @Test
    void shouldKeepPreviousDataAfterCancellationOrFileError() throws IOException {
        Path input = Files.writeString(directory.resolve("данные.txt"), "1;Анна;anna@example.org");
        String text = run("3\n\n" + input + "\n1\n1\n2\n" + IVAN + "q\n3\n" + input + "\n2\n4\n0\n");

        assertTrue(text.contains("Путь к файлу не может быть пустым"));
        assertTrue(text.contains("Ввод отменён"));
        assertTrue(text.contains("запрошено 2, найдено 1"));
        assertTrue(text.contains("User{id=1, name='Анна'"));
        assertFalse(text.contains("User{id=2"));
    }

    @Test
    void shouldPassFieldAndAlgorithmAndSaveTheLastResult() {
        algorithms.put("Первый", (data, comparator) -> fail("Выбран неверный алгоритм"));
        algorithms.put("Второй", (data, comparator) -> {
            assertSame(UserComparators.BY_NAME, comparator);
            data.set(0, data.set(1, data.get(0)));
        });
        String text = run("1\n2\n" + IVAN + ANNA + "5\n4\n2\nx\n2\n3\n1\n6\nresult.txt\n4\n0\n");

        assertEquals("Второй", actions.algorithm);
        assertEquals("NAME", actions.field);
        assertEquals("NORMAL", actions.mode);
        assertEquals(Path.of("result.txt"), actions.file);
        assertEquals(1, actions.saved.get(0).getId());
        assertEquals(2, actions.saved.get(1).getId());
        assertTrue(text.contains("Результат записан"));
        assertTrue(text.indexOf("User{id=1") < text.indexOf("User{id=2"));
    }

    @Test
    void shouldSelectEvenOnlyModeAndEmail() {
        algorithms.put("Выбор", (data, comparator) -> fail("Ожидался режим чётных ID"));
        run("2\n2\n5\n3\n1\n2\n6\nsorted.txt\n0\n");
        assertTrue(actions.evenOnly);
        assertEquals("EMAIL", actions.field);
        assertEquals("EVEN", actions.mode);
    }

    @Test
    void shouldResetSortDetailsAfterSuccessfulLoad() {
        algorithms.put("Выбор", (data, comparator) -> assertSame(UserComparators.BY_ID, comparator));
        String text = run("2\n1\n5\n1\n1\n1\n2\n1\n6\n0\n");
        assertNull(actions.file);
        assertTrue(text.contains("Сначала отсортируйте"));
    }

    @Test
    void shouldUseCurrentCollectionWhenCountingAndKeepItAvailable() {
        String text = run("1\n2\n" + ANNA + ANNA + "7\n" + ANNA + "x\n0\n3\n4\n0\n");
        assertEquals(3, actions.threads);
        assertEquals(2, actions.counted.size());
        assertEquals(actions.counted.get(0), actions.target);
        assertTrue(text.contains("встречается 2 раз(а)"));
        assertEquals(2, text.lines().filter(line -> line.startsWith("User{")).count());
    }

    @Test
    void shouldContinueAfterUnavailableAlgorithmOrModule() {
        actions.countUnavailable = true;
        String text = run("1\n1\n" + ANNA + "5\n7\n" + IVAN + "2\n4\n0\n");
        assertTrue(text.contains("Алгоритмы сортировки пока не подключены"));
        assertTrue(text.contains("модуль пока не подключён"));
        assertTrue(text.contains("User{id=1, name='Анна'"));
    }

    @Test
    void shouldKeepSortedResultWhenWritingFails() {
        algorithms.put("Выбор", (data, comparator) -> {});
        actions.writeError = true;
        String text = run("1\n1\n" + ANNA + "5\n1\n1\n1\n6\nbad.txt\n6\ngood.txt\n0\n");
        assertTrue(text.contains("Ошибка записи"));
        assertEquals(Path.of("good.txt"), actions.file);
        assertEquals("Анна", actions.saved.get(0).getName());
    }

    private static class RecordingActions extends MenuActions {
        private CustomList<User> saved;
        private Path file;
        private String algorithm;
        private String field;
        private String mode;
        private boolean evenOnly;
        private boolean writeError;
        private boolean countUnavailable;
        private CustomList<User> counted;
        private User target;
        private int threads;

        @Override
        public CustomList<User> load(UserDataSource source, int size) throws IOException {
            return TestUsers.load(source, size);
        }

        @Override
        public void sort(CustomList<User> users, UserField field, SortStrategy<User> algorithm, boolean evenOnly) {
            this.evenOnly = evenOnly;
            if (!evenOnly) {
                super.sort(users, field, algorithm, false);
            }
        }

        @Override
        public void append(Path file, CustomList<User> users, String algorithm, String field, String mode) throws IOException {
            if (writeError) {
                writeError = false;
                throw new IOException("Ошибка записи");
            }
            this.file = file;
            this.saved = users;
            this.algorithm = algorithm;
            this.field = field;
            this.mode = mode;
        }

        @Override
        public long count(CustomList<User> users, User target, int threads) {
            if (countUnavailable) {
                throw new UnsupportedOperationException();
            }
            this.counted = users;
            this.target = target;
            this.threads = threads;
            return 2;
        }
    }
}
