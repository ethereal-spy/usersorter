package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Класс для дозаписи результатов сортировки в файл.
 */
public class FileAppender {

    /**
     * Добавляет результаты сортировки в конец файла.
     *
     * @param filePath путь к файлу
     * @param users коллекция пользователей
     * @param algorithm название алгоритма сортировки
     * @param field поле сортировки
     * @param mode режим сортировки
     * @throws IOException если произошла ошибка записи
     */
    public void append(
            Path filePath,
            CustomList<User> users,
            String algorithm,
            String field,
            String mode
    ) throws IOException {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}