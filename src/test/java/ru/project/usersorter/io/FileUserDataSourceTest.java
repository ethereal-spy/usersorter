package ru.project.usersorter.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileUserDataSourceTest {

    @TempDir
    Path directory;

    private FileUserDataSource source(String content) throws IOException {
        Path file = Files.writeString(directory.resolve("users.txt"), content);
        return new FileUserDataSource(file);
    }

    @Test
    void shouldReadUtf8RecordsInOrderAndStopAtRequestedSize() throws IOException {
        FileUserDataSource input = source("\uFEFF1;Анна-Мария;anna@example.org\r\n"
                + "# комментарий\r\n\r\n2;Ivan Petrov;ivan@example.org\r\nbad record");
        CustomList<User> users = input.loadInto(2, new TestUsers());

        assertEquals(2, users.size());
        assertEquals(1, users.get(0).getId());
        assertEquals("Анна-Мария", users.get(0).getName());
        assertEquals("Ivan Petrov", users.get(1).getName());
        assertEquals("ivan@example.org", users.get(1).getEmail());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "7;Иван", "7;Иван;ivan@example.org;extra", "7;Иван;",
            "x;Иван;ivan@example.org", "0;Иван;ivan@example.org",
            "1000001;Иван;ivan@example.org", "7;Иван2;ivan@example.org", "7;Иван;bad"
    })
    void shouldReportPhysicalLineNumberOfInvalidRecord(String record) throws IOException {
        FileUserDataSource input = source("1;Анна;a@example.org\n\n# блок\n" + record + "\n2;Иван;i@example.org");
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> input.loadInto(2, new TestUsers()));

        assertTrue(error.getMessage().contains("Строка 4"), error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "1000001", "2147483648", "99999999999999999999", "abc"})
    void shouldExplainAllowedRangeForInvalidId(String id) throws IOException {
        FileUserDataSource input = source("# блок\n" + id + ";Иван;ivan@example.org");
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> input.load(1));

        assertTrue(error.getMessage().contains("Строка 2"));
        assertTrue(error.getMessage().contains("ожидается целое число в допустимых пределах"));
        assertTrue(error.getMessage().contains("от 1 до 1 000 000"));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 1_000_000})
    void shouldAcceptIdAtEitherBoundary(int id) throws IOException {
        FileUserDataSource input = source(id + ";Иван;ivan@example.org");
        assertEquals(id, input.load(1).get(0).getId());
    }

    @Test
    void shouldReportRequestedAndAvailableCountsWhenFileIsTooShort() throws IOException {
        FileUserDataSource input = source("# блок\n1;Анна;a@example.org\n\n");
        EOFException error = assertThrows(EOFException.class, () -> input.loadInto(3, new TestUsers()));

        assertTrue(error.getMessage().contains("запрошено 3"));
        assertTrue(error.getMessage().contains("найдено 1"));
    }

    @Test
    void shouldRejectEmptyFileWhenUserRequested() throws IOException {
        FileUserDataSource input = source("");
        assertThrows(EOFException.class, () -> input.loadInto(1, new TestUsers()));
    }

    @Test
    void shouldExplainMissingFileAndPreserveCause() {
        Path path = directory.resolve("-");
        FileUserDataSource input = new FileUserDataSource(path);
        IOException error = assertThrows(IOException.class, () -> input.load(1));

        assertEquals("Файл не найден: " + path, error.getMessage());
        assertInstanceOf(NoSuchFileException.class, error.getCause());
    }

    @Test
    void shouldReadExistingFileNamedHyphen() throws IOException {
        Path path = Files.writeString(directory.resolve("-"), "7;Иван;ivan@example.org");
        assertEquals(7, new FileUserDataSource(path).load(1).get(0).getId());
    }
}
