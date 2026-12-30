package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;
import ru.project.usersorter.validation.Validator;

import java.io.EOFException;
import java.io.IOException;
import java.io.LineNumberReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Читает записи {@code id;name;email} в кодировке UTF-8.
 * Пропускает пустые строки и комментарии с {@code #}, включая заголовки
 * блоков, которые добавляет {@link FileAppender}.
 */
public class FileUserDataSource implements UserDataSource {

    private static final int FIELD_COUNT = 3;
    private final Path filePath;

    /**
     * Создаёт источник для чтения из файла.
     *
     * @param filePath путь к файлу с пользователями
     */
    public FileUserDataSource(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "Не задан путь к файлу");
    }

    /**
     * {@inheritDoc}
     *
     * <p>Проверяет только первые {@code size} записей. При ошибке в записи
     * сообщает номер строки в исходном файле.</p>
     *
     * @throws IllegalArgumentException если размер отрицательный или запись некорректна
     * @throws EOFException если записей меньше, чем запрошено
     */
    @Override
    public CustomList<User> load(int size) throws IOException {
        return loadInto(size, new CustomList<>());
    }

    CustomList<User> loadInto(int size, CustomList<User> users) throws IOException {
        UserStreams.checkSize(size);
        if (size == 0) {
            return users;
        }
        int initialSize;
        try (LineNumberReader reader = new LineNumberReader(
                Files.newBufferedReader(filePath, StandardCharsets.UTF_8))) {
            initialSize = users.size();
            reader.lines()
                    .map(line -> reader.getLineNumber() == 1 && line.startsWith("\uFEFF") ? line.substring(1) : line)
                    .filter(line -> !line.isBlank() && !line.stripLeading().startsWith("#"))
                    .limit(size)
                    .map(line -> parseUser(line, reader.getLineNumber()))
                    .forEachOrdered(users::add);
        } catch (NoSuchFileException e) {
            throw new IOException("Файл не найден: " + filePath, e);
        } catch (AccessDeniedException e) {
            throw new IOException("Нет прав на чтение файла: " + filePath, e);
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
        int loaded = users.size() - initialSize;
        if (loaded < size) {
            throw new EOFException("Файл " + filePath + ", запрошено " + size + ", найдено " + loaded);
        }
        return users;
    }

    private User parseUser(String line, int lineNumber) {
        String[] fields = line.split(";", -1);
        try {
            if (fields.length != FIELD_COUNT) {
                throw new IllegalArgumentException("Ожидается запись в формате id;name;email");
            }
            return new User.Builder()
                    .id(parseId(fields[0]))
                    .name(fields[1])
                    .email(fields[2].strip())
                    .build();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Строка " + lineNumber + ". " + e.getMessage(), e);
        }
    }

    private int parseId(String value) {
        try {
            int id = Integer.parseInt(value.strip());
            Validator.validateId(id);
            return id;
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Для ID ожидается целое число в допустимых пределах (от 1 до 1 000 000).", e);
        }
    }
}
