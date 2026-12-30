package ru.project.usersorter.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(10)
class WebServiceTest {

    @TempDir
    Path dataDir;

    @Test
    void shouldAllowOnlyFilesInsideDataDirectory() {
        WebService service = new WebService(dataDir);
        Path base = dataDir.toAbsolutePath().normalize();

        assertEquals(base.resolve("users.txt"), service.resolveDataFile("users.txt"));
        assertEquals(base.resolve("users.txt"), service.resolveDataFile("  users.txt  "));
        assertEquals(base.resolve("sub").resolve("users.txt"), service.resolveDataFile("sub/users.txt"));
    }

    @Test
    void shouldRejectEmptyTraversalAbsoluteAndInvalidPaths() {
        WebService service = new WebService(dataDir);

        IllegalArgumentException empty = assertThrows(IllegalArgumentException.class,
                () -> service.resolveDataFile("   "));
        assertTrue(empty.getMessage().contains("Укажите имя файла"));

        IllegalArgumentException currentDir = assertThrows(IllegalArgumentException.class,
                () -> service.resolveDataFile("."));
        assertTrue(currentDir.getMessage().contains("Файл должен находиться внутри папки data/."));

        IllegalArgumentException traversal = assertThrows(IllegalArgumentException.class,
                () -> service.resolveDataFile("../outside.txt"));
        assertTrue(traversal.getMessage().contains("Файл должен находиться внутри папки data/."));

        IllegalArgumentException nestedTraversal = assertThrows(IllegalArgumentException.class,
                () -> service.resolveDataFile("sub/../../outside.txt"));
        assertTrue(nestedTraversal.getMessage().contains("Файл должен находиться внутри папки data/."));

        String absolute = dataDir.resolve("users.txt").toAbsolutePath().toString();
        IllegalArgumentException absolutePath = assertThrows(IllegalArgumentException.class,
                () -> service.resolveDataFile(absolute));
        assertTrue(absolutePath.getMessage().contains("без абсолютного пути"));

        IllegalArgumentException invalid = assertThrows(IllegalArgumentException.class,
                () -> service.resolveDataFile("bad" + (char) 0 + "name.txt"));
        assertTrue(invalid.getMessage().contains("Недопустимый путь к файлу"));
    }

    @Test
    void shouldRejectNullConstructorArguments() {
        assertThrows(IllegalArgumentException.class, () -> new WebService(null));
        assertThrows(IllegalArgumentException.class, () -> new WebService(dataDir, null));
    }

    @Test
    void shouldConsumeFlashOnlyForGetSnapshot() {
        WebService service = new WebService(dataDir);
        service.loadManual("2", "Анна", "anna@example.org");

        WebService.Snapshot errorSnapshot = service.snapshotForError();
        assertNotNull(errorSnapshot.flash());
        assertEquals("Коллекция загружена.", errorSnapshot.flash().title());
        assertEquals("manual", errorSnapshot.activeTab());

        WebService.Snapshot getSnapshot = service.snapshotForGet();
        assertNotNull(getSnapshot.flash());
        assertEquals("Коллекция загружена.", getSnapshot.flash().title());
        assertNull(service.snapshotForGet().flash());
        assertNull(service.snapshotForError().flash());
    }

    @Test
    void shouldRememberActiveLoadTab() throws IOException {
        Files.writeString(dataDir.resolve("users.txt"), "2;Анна;anna@example.org\n", StandardCharsets.UTF_8);
        WebService service = new WebService(dataDir);

        assertEquals("manual", service.snapshotForGet().activeTab());

        service.loadRandom("1");
        assertEquals("random", service.snapshotForGet().activeTab());

        service.loadManual("2", "Анна", "anna@example.org");
        assertEquals("manual", service.snapshotForGet().activeTab());

        service.loadFile("users.txt", "1");
        assertEquals("file", service.snapshotForGet().activeTab());

        assertThrows(IllegalArgumentException.class, () -> service.loadFile("../outside.txt", "1"));
        assertEquals("file", service.snapshotForGet().activeTab());
    }
}
