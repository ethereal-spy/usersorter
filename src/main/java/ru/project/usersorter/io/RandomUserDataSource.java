package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

/**
 * Источник случайно сгенерированных пользователей.
 */
public class RandomUserDataSource implements UserDataSource {

    /**
     * Создаёт источник случайных данных.
     */
    public RandomUserDataSource() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CustomList<User> load(int size) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
