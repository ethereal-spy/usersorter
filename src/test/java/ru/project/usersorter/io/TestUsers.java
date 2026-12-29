package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Тестовые данные для проверки ввода и меню независимо от модуля коллекции. */
public final class TestUsers extends CustomList<User> {
    private final List<User> data = new ArrayList<>();

    public static CustomList<User> load(UserDataSource source, int size) throws IOException {
        if (source instanceof ManualUserDataSource manual) {
            return manual.loadInto(size, new TestUsers());
        }
        if (source instanceof RandomUserDataSource random) {
            return random.loadInto(size, new TestUsers());
        }
        if (source instanceof FileUserDataSource file) {
            return file.loadInto(size, new TestUsers());
        }
        throw new AssertionError("Неизвестный источник данных");
    }

    @Override
    public void add(User user) {
        data.add(user);
    }

    @Override
    public User get(int index) {
        return data.get(index);
    }

    @Override
    public User set(int index, User item) {
        return data.set(index, item);
    }

    @Override
    public int size() {
        return data.size();
    }

    @Override
    public boolean isEmpty() {
        return data.isEmpty();
    }

    @Override
    public Iterator<User> iterator() {
        return data.iterator();
    }
}
