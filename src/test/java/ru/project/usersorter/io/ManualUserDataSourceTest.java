package ru.project.usersorter.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CancellationException;

import static org.junit.jupiter.api.Assertions.*;

class ManualUserDataSourceTest {

    @Test
    void shouldReadSeveralUsersAndLeaveScannerOpenForMenu() {
        try (Scanner scanner = new Scanner("1\nИван\nivan@example.org\n2\nAnna\nanna@example.org\n0\n")) {
            ManualUserDataSource source = new ManualUserDataSource(scanner, message -> {});
            CustomList<User> users = source.loadInto(2, new TestUsers());

            assertEquals(2, users.size());
            assertEquals("Иван", users.get(0).getName());
            assertEquals("anna@example.org", users.get(1).getEmail());
            assertEquals("0", scanner.nextLine());
        }
    }

    @Test
    void shouldRepeatOnlyInvalidFieldAndReportErrors() {
        String input = "x\n0\n17\nИван3\nИван Петров\nнет\nivan@example.org\n";
        List<String> messages = new ArrayList<>();
        try (Scanner scanner = new Scanner(input)) {
            User user = new ManualUserDataSource(scanner, messages::add).loadInto(1, new TestUsers()).get(0);

            assertEquals(17, user.getId());
            assertEquals("Иван Петров", user.getName());
            assertEquals("ivan@example.org", user.getEmail());
            assertEquals(4, messages.stream().filter(message -> !message.contains("q для отмены")).count());
            assertTrue(messages.stream().noneMatch(String::isBlank));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"q\n", "7\n Q \n", "7\nИван\nq\n", "1\nИван\ni@example.org\nq\n"})
    void shouldCancelOnAnyField(String input) {
        try (Scanner scanner = new Scanner(input + "menu\n")) {
            ManualUserDataSource source = new ManualUserDataSource(scanner, message -> {});
            assertThrows(CancellationException.class, () -> source.loadInto(2, new TestUsers()));
            assertEquals("menu", scanner.nextLine());
        }
    }

    @Test
    void shouldStopWhenInputEndsInsideRecord() {
        try (Scanner scanner = new Scanner("1\nИван")) {
            ManualUserDataSource source = new ManualUserDataSource(scanner, message -> {});
            assertThrows(CancellationException.class, () -> source.load(1));
        }
    }
}
