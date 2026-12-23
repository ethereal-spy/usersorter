package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Читает файл в кодировке UTF-8. Каждая строка содержит одну запись
 * в формате {@code id;name;email}.
 */
public class FileUserDataSource implements UserDataSource {

    /**
     * Создаёт источник для чтения из файла.
     *
     * @param filePath путь к файлу с пользователями
     */
    public FileUserDataSource(Path filePath) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * {@inheritDoc}
     *
     * @throws IllegalArgumentException если размер отрицательный или запись
     *         не прошла проверку. В этом случае сообщение содержит номер строки
     */
    @Override
    public CustomList<User> load(int size) throws IOException {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
