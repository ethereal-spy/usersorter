package ru.project.usersorter.validation;

/**
 * Валидация полей User
 */

public class Validator {

    /**
     * проверяет id: целое, в диапазоне 1-100000
     *
     * @throws IllegalArgumentException, если id вне диапазона
     */

    public static void validateId(int id) {
        if ((id < 1) || (id > 100000)) {
            throw new IllegalArgumentException("недопустимый id");
        }
    }

    /**
     * проверяет name: не пустое, длина строки 2-100 символов, содержит буквы кир.
     *
     * @throws IllegalArgumentException, если name некорректно
     */

    public static void validateName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("имя не может быть пустое");
        }
        if ((name.length() < 2) || (name.length() > 100)) {
            throw new IllegalArgumentException("недопустимая длина имени");
        }
        if (!name.matches("^[а-яА-ЯёЁ]+$")) {
            throw new IllegalArgumentException("имя содержит недопустимые символы");
        }
    }

    /**
     * проверяет email: не пустое, длина строки не более 254 символов, содержит буквы лат., цифры и _
     *
     * @throws IllegalArgumentException, если email некорректно
     */

    public static void validateEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("email не может быть пустой");
        }
        if (email.length() > 254) {
            throw new IllegalArgumentException("недопустимая длина email");
        }
        if (!email.matches("^[a-z0-9_]+(\\.[a-z0-9_]+)*@[a-z0-9]+(\\.[a-z0-9]+)$")) {
            throw new IllegalArgumentException("email содержит недопустимые символы");
        }
    }
}
