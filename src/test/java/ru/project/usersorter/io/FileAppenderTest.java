package ru.project.usersorter.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileAppenderTest {

    @Test
    void shouldCreateFileAndWriteUsers() throws IOException {

        CustomList<User> users = new CustomList<>();
        FileAppender fileAppender = new FileAppender();

        users.add(createUser(1));
        users.add(createUser(2));

        Path filePath = tempDir.resolve("results.txt");

        fileAppender.append(filePath, users, "BubbleSort", "id", "ASC");

        assertTrue(Files.exists(filePath));

        List<String> lines = Files.readAllLines(filePath);

        assertEquals("# algorithm=BubbleSort;field=id;mode=ASC;size=2", lines.get(0));
        assertEquals("1;Test User;user1@test.com", lines.get(1));
        assertEquals("2;Test User;user2@test.com", lines.get(2));
        assertEquals("", lines.get(3));
        assertEquals(4, lines.size());

    }

    @Test
    void shouldAppendUsersToExistingFile() throws IOException {

        CustomList<User> firstUsers = new CustomList<>();
        CustomList<User> secondUsers = new CustomList<>();

        FileAppender fileAppender = new FileAppender();

        firstUsers.add(createUser(1));
        firstUsers.add(createUser(2));
        firstUsers.add(createUser(3));
        firstUsers.add(createUser(4));

        secondUsers.add(createUser(5));
        secondUsers.add(createUser(6));
        secondUsers.add(createUser(7));
        secondUsers.add(createUser(8));

        Path filePath = tempDir.resolve("results.txt");

        fileAppender.append(filePath, firstUsers, "BubbleSort", "id", "ASC");
        fileAppender.append(filePath, secondUsers, "QuickSort", "name", "DESC");

        List<String> lines = Files.readAllLines(filePath);

        assertEquals("# algorithm=BubbleSort;field=id;mode=ASC;size=4", lines.get(0));
        assertEquals("1;Test User;user1@test.com", lines.get(1));
        assertEquals("2;Test User;user2@test.com", lines.get(2));
        assertEquals("3;Test User;user3@test.com", lines.get(3));
        assertEquals("4;Test User;user4@test.com", lines.get(4));

        assertEquals("# algorithm=QuickSort;field=name;mode=DESC;size=4", lines.get(6));
        assertEquals("5;Test User;user5@test.com", lines.get(7));
        assertEquals("6;Test User;user6@test.com", lines.get(8));
        assertEquals("7;Test User;user7@test.com", lines.get(9));
        assertEquals("8;Test User;user8@test.com", lines.get(10));

        assertEquals("", lines.get(5));
        assertEquals("", lines.get(11));

        assertEquals(12, lines.size());

    }

    @Test
    void shouldCreateDirectoriesIfTheyDoNotExist() throws IOException {

        CustomList<User> users = new CustomList<>();
        users.add(createUser(1));

        FileAppender fileAppender = new FileAppender();

        Path filePath = tempDir.resolve("nested").resolve("results").resolve("output.txt");

        fileAppender.append(filePath, users, "BubbleSort", "id", "ASC");

        assertTrue(Files.exists(filePath));
        assertTrue(Files.exists(tempDir.resolve("nested")));
        assertTrue(Files.exists(tempDir.resolve("nested").resolve("results")));

    }

    @Test
    void shouldThrowExceptionWhenCollectionContainsNull() {

        CustomList<User> users = new CustomList<>();
        users.add(createUser(1));
        users.add(null);

        FileAppender fileAppender = new FileAppender();

        Path filePath = tempDir.resolve("null-user.txt");

        assertThrows(NullPointerException.class, () -> fileAppender.append(filePath, users, "BubbleSort", "id", "ASC"));

        assertTrue(Files.notExists(filePath));

    }

    @Test
    void shouldThrowExceptionWhenCollectionIsNull() {

        FileAppender fileAppender = new FileAppender();
        Path filePath = tempDir.resolve("null-collection.txt");

        assertThrows(NullPointerException.class, () -> fileAppender.append(filePath, null, "BubbleSort", "id", "ASC"));

        assertTrue(Files.notExists(filePath));

    }

    @Test
    void shouldAppendEmptyCollection() throws IOException {

        CustomList<User> users = new CustomList<>();
        FileAppender fileAppender = new FileAppender();
        Path filePath = tempDir.resolve("empty-users.txt");

        fileAppender.append(filePath, users, "BubbleSort", "id", "ASC");

        List<String> lines = Files.readAllLines(filePath);
        assertEquals("# algorithm=BubbleSort;field=id;mode=ASC;size=0", lines.get(0));
        assertEquals(2, lines.size());

    }

    @Test
    void shouldThrowIOExceptionWhenPathIsDirectory() throws IOException {

        CustomList<User> users = new CustomList<>();
        users.add(createUser(1));

        FileAppender fileAppender = new FileAppender();

        Path filePath = tempDir.resolve("existing-directory.txt");
        Files.createDirectory(filePath);

        IOException exception = assertThrows(IOException.class, () -> fileAppender.append(filePath, users, "BubbleSort", "id", "ASC"));

        assertTrue(exception.getMessage().contains("Не удалось сохранить результаты сортировки в файл"));

    }

    private User createUser(int id) {
        return new User.Builder().id(id).name("Test User").email("user" + id + "@test.com").build();
    }


    @TempDir
    Path tempDir;


}
