package ru.project.usersorter.comparator;

import ru.project.usersorter.model.User;
import ru.project.usersorter.model.UserField;

import java.util.Comparator;

/**
 * Компараторы для сортировки пользователей по полям id, name, email.
 */

public class UserComparators {

    public static final Comparator<User> BY_ID = (a, b) -> Integer.compare(a.getId(), b.getId());
    public static final Comparator<User> BY_NAME = (a, b) -> a.getName().compareTo(b.getName());
    public static final Comparator<User> BY_EMAIL = (a, b) -> a.getEmail().compareTo(b.getEmail());

    /**
     * Возвращает компаратор по полю.
     *
     * @param field поле (ID, NAME, EMAIL)
     * @return компаратор
     */

    public static Comparator<User> by(UserField field) {
        if (field == null) {
            throw new IllegalArgumentException("Поле не может быть пустым");
        }
        return switch (field) {
            case ID -> BY_ID;
            case NAME -> BY_NAME;
            case EMAIL -> BY_EMAIL;
        };
    }
}

