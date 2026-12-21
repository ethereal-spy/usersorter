package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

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
     * @param field поле, по которому выполнялась сортировка
     * @param mode режим сортировки
     */
    public void append(
            String filePath,
            CustomList<User> users,
            String algorithm,
            String field,
            String mode
    ) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}