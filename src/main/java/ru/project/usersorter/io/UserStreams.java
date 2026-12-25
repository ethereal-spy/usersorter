package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.util.function.Supplier;
import java.util.stream.Stream;

final class UserStreams {

    private UserStreams() {
    }

    static void checkSize(int size) {
        if (size < 0) {
            throw new IllegalArgumentException("Размер должен быть не меньше 0, получено " + size);
        }
    }

    static CustomList<User> generate(int size, Supplier<User> nextUser) {
        checkSize(size);
        CustomList<User> users = new CustomList<>();
        Stream.generate(nextUser).limit(size).forEachOrdered(users::add);
        return users;
    }
}
