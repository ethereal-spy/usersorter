package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.util.Random;

/**
 * Источник случайно сгенерированных пользователей.
 */
public class RandomUserDataSource implements UserDataSource {

    private static final int MIN_ID = 1;
    private static final int MAX_ID = 1_000_000;
    private static final String[] NAMES = {
            "Анна", "Борис", "Вера", "Денис", "Елена", "Иван", "Мария", "Сергей"
    };
    private final Random random;

    /**
     * Создаёт источник с собственным генератором случайных чисел.
     */
    public RandomUserDataSource() {
        random = new Random();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CustomList<User> load(int size) {
        return loadInto(size, new CustomList<>());
    }

    CustomList<User> loadInto(int size, CustomList<User> users) {
        return UserStreams.generate(size, this::randomUser, users);
    }

    private User randomUser() {
        int id = random.nextInt(MIN_ID, MAX_ID + 1);
        return new User.Builder()
                .id(id)
                .name(NAMES[random.nextInt(NAMES.length)])
                .email("user" + id + "@example.com")
                .build();
    }
}
