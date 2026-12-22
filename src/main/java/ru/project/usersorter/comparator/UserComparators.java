package ru.project.usersorter.comparator;

import ru.project.usersorter.model.User;
import ru.project.usersorter.model.UserField;

import java.util.Comparator;

public class UserComparators {

    public static final Comparator<User> BY_ID = (a, b) -> Integer.compare(a.getId(), b.getId());
    public static final Comparator<User> BY_NAME = (a, b) -> a.getName().compareTo(b.getName());
    public static final Comparator<User> BY_EMAIL = (a, b) -> a.getEmail().compareTo(b.getEmail());

    public static Comparator<User> by(UserField field) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
