package ru.project.usersorter.counter;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Timeout(10)
class OccurrenceCounterTest {

    private static final User TARGET = user(10, "Иван", "ivan@example.com");
    private static final User OTHER = user(11, "Петр", "petr@example.com");

    private final OccurrenceCounter counter = new OccurrenceCounter();

    @Test
    void countReturnsZeroForEmptyCollection() {
        assertEquals(0L, counter.count(new CustomList<>(), TARGET, 4));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 100, 1_000_000})
    void countFindsOccurrencesAcrossChunkBoundaries(int threads) {
        CustomList<User> data = listOf(
                TARGET, OTHER, TARGET, TARGET, OTHER, TARGET, TARGET
        );

        assertEquals(5L, counter.count(data, TARGET, threads));
    }

    @Test
    void countReturnsZeroWhenTargetIsAbsent() {
        CustomList<User> data = listOf(
                OTHER,
                user(12, "Анна", "anna@example.com"),
                user(13, "Мария", "maria@example.com")
        );

        assertEquals(0L, counter.count(data, TARGET, 3));
    }

    @Test
    void countMatchesOnlyUsersEqualByAllFields() {
        CustomList<User> data = listOf(
                TARGET,
                user(10, "Анна", "anna@example.com"),     // другой name и email
                user(11, "Иван", "ivan@example.com"),     // другой id
                user(10, "Иван", "ivan2@example.com"),    // другой email
                user(10, "Анна", "ivan@example.com")      // другой name
        );

        assertEquals(1L, counter.count(data, TARGET, 2));
    }

    @Test
    void countIgnoresNullElements() {
        CustomList<User> data = new CustomList<>();
        data.add(null);
        data.add(TARGET);
        data.add(null);
        data.add(OTHER);
        data.add(TARGET);

        assertEquals(2L, counter.count(data, TARGET, 3));
    }

    @Test
    void countDoesNotModifyCollection() {
        CustomList<User> data = listOf(TARGET, OTHER, TARGET);

        assertEquals(2L, counter.count(data, TARGET, 2));
        assertEquals(3, data.size());
        assertSame(TARGET, data.get(0));
        assertSame(OTHER, data.get(1));
        assertSame(TARGET, data.get(2));
    }

    @Test
    void countRejectsNullData() {
        assertThrows(IllegalArgumentException.class,
                () -> counter.count(null, TARGET, 2));
    }

    @Test
    void countRejectsNullTarget() {
        assertThrows(IllegalArgumentException.class,
                () -> counter.count(listOf(TARGET), null, 2));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void countRejectsNonPositiveThreadCount(int threads) {
        CustomList<User> empty = new CustomList<>();

        assertThrows(IllegalArgumentException.class,
                () -> counter.count(empty, TARGET, threads));
        assertThrows(IllegalArgumentException.class,
                () -> counter.count(listOf(TARGET), TARGET, threads));
    }

    @RepeatedTest(20)
    void countReturnsStableResultForLargeCollection() {
        CustomList<User> data = new CustomList<>();
        int size = 2_000;
        long expected = 0;

        for (int i = 0; i < size; i++) {
            if (i % 4 == 0) {
                data.add(TARGET);
                expected++;
            } else {
                data.add(user(1_000 + i, "Анна", "anna" + i + "@example.com"));
            }
        }

        assertEquals(expected, counter.count(data, TARGET, 4));
    }

    @Test
    void countCanBeCalledConcurrently() throws Exception {
        CustomList<User> data = new CustomList<>();
        int size = 1_000;
        for (int i = 0; i < size; i++) {
            data.add(i % 2 == 0 ? TARGET : OTHER);
        }

        int calls = 8;
        ExecutorService executor = Executors.newFixedThreadPool(calls);
        try {
            List<Future<Long>> futures = new ArrayList<>(calls);
            for (int i = 0; i < calls; i++) {
                User target = i % 2 == 0 ? TARGET : OTHER;
                futures.add(executor.submit(() -> counter.count(data, target, 3)));
            }

            for (Future<Long> future : futures) {
                assertEquals(size / 2, future.get().longValue());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void countAndPrintPrintsCountInContractFormat() {
        CustomList<User> data = listOf(TARGET, OTHER, TARGET, TARGET);

        String output = captureStdout(() -> counter.countAndPrint(data, TARGET, 3));

        assertEquals(
                "Пользователь " + TARGET + " встречается 3 раз(а)" + System.lineSeparator(),
                output
        );
    }

    @Test
    void countAndPrintPrintsZeroForEmptyCollection() {
        String output = captureStdout(
                () -> counter.countAndPrint(new CustomList<>(), TARGET, 4)
        );

        assertEquals(
                "Пользователь " + TARGET + " встречается 0 раз(а)" + System.lineSeparator(),
                output
        );
    }

    @Test
    void countAndPrintPrintsZeroWhenNoMatches() {
        String output = captureStdout(
                () -> counter.countAndPrint(listOf(OTHER, OTHER), TARGET, 2)
        );

        assertEquals(
                "Пользователь " + TARGET + " встречается 0 раз(а)" + System.lineSeparator(),
                output
        );
    }

    @Test
    void countAndPrintValidatesArgumentsBeforePrinting() {
        String output = captureStdout(() -> {
            assertThrows(IllegalArgumentException.class,
                    () -> counter.countAndPrint(null, TARGET, 2));
            assertThrows(IllegalArgumentException.class,
                    () -> counter.countAndPrint(new CustomList<>(), null, 2));
            assertThrows(IllegalArgumentException.class,
                    () -> counter.countAndPrint(new CustomList<>(), TARGET, 0));
        });

        assertEquals("", output);
    }

    private static User user(int id, String name, String email) {
        return new User.Builder()
                .id(id)
                .name(name)
                .email(email)
                .build();
    }

    private static CustomList<User> listOf(User... users) {
        CustomList<User> list = new CustomList<>();
        for (User user : users) {
            list.add(user);
        }
        return list;
    }

    private static String captureStdout(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
