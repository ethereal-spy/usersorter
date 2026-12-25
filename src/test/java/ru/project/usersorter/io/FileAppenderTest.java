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

class FileAppenderTest {

    @TempDir
    Path directory;

    private final FileAppender appender = new FileAppender();
    private final CustomList<User> users = new CustomList<>();
    private final User anna = new User.Builder().id(1).name("Анна").email("anna@example.org").build();
    private final User ivan = new User.Builder().id(2).name("Иван").email("ivan@example.org").build();

    @Test
    void shouldCreateParentDirectoriesAndWriteBlockInCollectionOrder() throws IOException {
        Path file = directory.resolve("output/sorted/users.txt");
        users.add(ivan);
        users.add(anna);
        appender.append(file, users, "Selection", "ID", "DESC");

        assertEquals(List.of(
                "# algorithm=Selection;field=ID;mode=DESC;size=2",
                "2;Иван;ivan@example.org",
                "1;Анна;anna@example.org",
                ""
        ), Files.readAllLines(file));
    }

    @Test
    void shouldKeepBothBlocksReadableIncludingDuplicates() throws IOException {
        Path file = directory.resolve("users.txt");
        users.add(anna);
        users.add(ivan);
        appender.append(file, users, "Bubble", "NAME", "NORMAL");
        users.clear();
        users.add(ivan);
        appender.append(file, users, "Insertion", "ID", "EVEN");

        CustomList<User> loaded = new FileUserDataSource(file).load(3);
        assertEquals(List.of(anna, ivan, ivan), loaded.stream().toList());
        assertTrue(Files.readString(file).contains("# algorithm=Insertion;field=ID;mode=EVEN;size=1"));
    }

    @Test
    void shouldSeparateHeaderFromExistingUnterminatedLine() throws IOException {
        Path file = Files.writeString(directory.resolve("users.txt"), "1;Анна;anna@example.org");
        users.add(ivan);
        appender.append(file, users, "Bubble", "ID", "NORMAL");

        assertEquals(List.of(anna, ivan), new FileUserDataSource(file).load(2).stream().toList());
    }

    @Test
    void shouldWriteHeaderForEmptyCollection() throws IOException {
        Path file = directory.resolve("users.txt");
        appender.append(file, users, "Bubble", "ID", "NORMAL");
        assertEquals(List.of("# algorithm=Bubble;field=ID;mode=NORMAL;size=0", ""), Files.readAllLines(file));
    }

    @Test
    void shouldRejectNullUserBeforeChangingFile() throws IOException {
        Path file = Files.writeString(directory.resolve("users.txt"), "original");
        users.add(anna);
        users.add(null);
        assertThrows(IllegalArgumentException.class,
                () -> appender.append(file, users, "Bubble", "ID", "NORMAL"));
        assertEquals("original", Files.readString(file));
    }

    @Test
    void shouldRejectLineBreakInHeaderBeforeCreatingFile() {
        Path file = directory.resolve("users.txt");
        assertThrows(IllegalArgumentException.class,
                () -> appender.append(file, users, "Bubble\n", "ID", "NORMAL"));
        assertFalse(Files.exists(file));
    }

    @Test
    void shouldReportDestinationWhenParentIsAFile() throws IOException {
        Path parent = Files.writeString(directory.resolve("output"), "original");
        Path file = parent.resolve("users.txt");
        IOException error = assertThrows(IOException.class,
                () -> appender.append(file, users, "Bubble", "ID", "NORMAL"));
        assertTrue(error.getMessage().contains(file.toString()));
        assertInstanceOf(IOException.class, error.getCause());
        assertEquals("original", Files.readString(parent));
    }

    @Test
    void shouldReportWriteFailure() {
        IOException error = assertThrows(IOException.class,
                () -> appender.append(directory, users, "Bubble", "ID", "NORMAL"));
        assertTrue(error.getMessage().contains(directory.toString()));
    }
}
