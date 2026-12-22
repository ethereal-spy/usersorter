package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.IOException;

/**
 * Источник данных о пользователях.
 */
public interface UserDataSource {

    /**
     * Загружает заданное количество пользователей.
     *
     * @param size количество пользователей
     * @return коллекция из {@code size} пользователей
     * @throws IllegalArgumentException если размер отрицательный
     * @throws IOException если не удалось прочитать данные
     */
    CustomList<User> load(int size) throws IOException;
}
