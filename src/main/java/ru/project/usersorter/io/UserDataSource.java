package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.IOException;

/**
 * Источник данных о пользователях.
 */
public interface UserDataSource {

    /**
     * Загружает ровно {@code size} пользователей. При нулевом размере
     * возвращает пустую коллекцию без обращения к источнику.
     *
     * @param size количество пользователей
     * @return коллекция из {@code size} пользователей
     * @throws IllegalArgumentException если размер отрицательный или запись в файле некорректна
     * @throws IOException если файл не удалось прочитать или в нём недостаточно записей
     * @throws java.util.concurrent.CancellationException если ручной ввод прерван
     */
    CustomList<User> load(int size) throws IOException;
}
