package ru.project.usersorter.service;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.comparator.UserComparators;
import ru.project.usersorter.counter.OccurrenceCounter;
import ru.project.usersorter.io.FileAppender;
import ru.project.usersorter.io.UserDataSource;
import ru.project.usersorter.model.User;
import ru.project.usersorter.model.UserField;
import ru.project.usersorter.sort.SortContext;
import ru.project.usersorter.sort.SortStrategy;
import ru.project.usersorter.sort.evenodd.EvenOddSort;

import java.io.IOException;
import java.nio.file.Path;

/** Передаёт команды меню и веб-интерфейса модулям приложения. */
public class MenuActions {

    public CustomList<User> load(UserDataSource source, int size) throws IOException {
        return source.load(size);
    }

    public void sort(CustomList<User> users, UserField field, SortStrategy<User> algorithm, boolean evenOnly) {
        SortStrategy<User> strategy = evenOnly ? new EvenOddSort(algorithm, User::getId) : algorithm;
        new SortContext<>(strategy).execute(users, UserComparators.by(field));
    }

    public void append(Path file, CustomList<User> users, String algorithm, String field, String mode) throws IOException {
        new FileAppender().append(file, users, algorithm, field, mode);
    }

    public long count(CustomList<User> users, User target, int threads) {
        return new OccurrenceCounter().count(users, target, threads);
    }
}
