package ru.project.usersorter.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;
import ru.project.usersorter.validation.Validator;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class UserDataSourceTest {

    @TempDir
    Path directory;

    @Test
    void shouldRejectNegativeSizeBeforeReading() {
        try (Scanner scanner = new Scanner("")) {
            UserDataSource manual = new ManualUserDataSource(scanner, message -> fail(message));
            UserDataSource file = new FileUserDataSource(directory.resolve("missing.txt"));
            UserDataSource random = new RandomUserDataSource();

            assertThrows(IllegalArgumentException.class, () -> manual.load(-1));
            assertThrows(IllegalArgumentException.class, () -> file.load(-1));
            assertThrows(IllegalArgumentException.class, () -> random.load(-1));
        }
    }

    @Test
    void shouldLoadZeroUsersWithoutReading() throws IOException {
        try (Scanner scanner = new Scanner("menu")) {
            UserDataSource manual = new ManualUserDataSource(scanner, message -> fail(message));
            UserDataSource file = new FileUserDataSource(directory.resolve("missing.txt"));
            assertTrue(TestUsers.load(manual, 0).isEmpty());
            assertTrue(TestUsers.load(file, 0).isEmpty());
            assertTrue(TestUsers.load(new RandomUserDataSource(), 0).isEmpty());
            assertEquals("menu", scanner.nextLine());
        }
    }

    @Test
    void shouldGenerateRequestedNumberOfValidUsers() {
        int count = 1_000;
        CustomList<User> users = new RandomUserDataSource().loadInto(count, new TestUsers());

        assertEquals(count, users.size());
        for (User user : users) {
            Validator.validateId(user.getId());
            Validator.validateName(user.getName());
            Validator.validateEmail(user.getEmail());
        }
    }
}
