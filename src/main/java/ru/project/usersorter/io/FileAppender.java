package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Класс для дозаписи результатов сортировки в файл.
 */
public class FileAppender {

    /**
     * Создаёт объект для дозаписи результатов в файлы.
     */
    public FileAppender() {
    }

    /**
     * Добавляет в конец файла UTF-8 заголовок с параметрами сортировки,
     * записи {@code id;name;email} в порядке обхода коллекции и пустую строку.
     * Создаёт недостающие каталоги и файл.
     *
     * @param filePath путь к файлу
     * @param users коллекция пользователей
     * @param algorithm название алгоритма сортировки
     * @param field поле сортировки
     * @param mode режим сортировки
     * @throws IllegalArgumentException если коллекция содержит {@code null}
     *         или в заголовке есть перевод строки
     * @throws IOException если произошла ошибка записи
     */
    public void append(
            Path filePath,
            CustomList<User> users,
            String algorithm,
            String field,
            String mode
    ) throws IOException {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i) == null) {
                throw new IllegalArgumentException("Пользователь с индексом " + i + " не задан");
            }
        }
        String header = "# algorithm=%s;field=%s;mode=%s;size=%d"
                .formatted(algorithm, field, mode, users.size());
        if (header.contains("\n") || header.contains("\r")) {
            throw new IllegalArgumentException("Параметры сортировки должны занимать одну строку");
        }

        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            writeBlock(filePath, users, header);
        } catch (IOException e) {
            throw new IOException("Не удалось дописать результаты в файл " + filePath, e);
        }
    }

    private void writeBlock(Path filePath, CustomList<User> users, String header) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (needsLineBreak(filePath)) {
                writer.newLine();
            }
            writer.write(header);
            writer.newLine();
            for (User user : users) {
                writer.write(user.getId() + ";" + user.getName() + ";" + user.getEmail());
                writer.newLine();
            }
            writer.newLine();
        }
    }

    private boolean needsLineBreak(Path filePath) throws IOException {
        long length = Files.size(filePath);
        if (length == 0) {
            return false;
        }
        try (SeekableByteChannel channel = Files.newByteChannel(filePath)) {
            ByteBuffer last = ByteBuffer.allocate(1);
            channel.position(length - 1);
            channel.read(last);
            return last.get(0) != '\n' && last.get(0) != '\r';
        }
    }
}
