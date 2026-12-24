package ru.project.usersorter.validation;

/**
 * Валидация полей User
 */

public class Validator {

    /**
     * проверяет id: целое, в диапазоне 1-1000000
     *
     * @throws IllegalArgumentException, если id вне диапазона
     */

    public static void validateId(int id) {
        if ((id < 1) || (id > 1000000)) {
            throw new IllegalArgumentException("недопустимый id, допустимый диапазон 1-1000000");
        }
    }

    /**
     * проверяет name: не пустое, длина строки 2-50 символов, содержит буквы (кир. и лат.), пробел и дефис
     *
     * @throws IllegalArgumentException, если name некорректно
     */

    public static void validateName(String name) {
        if ((name == null) || name.isBlank()) {
            throw new IllegalArgumentException("имя не может быть пустое");
        }
        if (name.matches("^-+$")) {
            throw new IllegalArgumentException("имя не может состоять только из дефисов");
        }
        if ((name.length() < 2) || (name.length() > 50)) {
            throw new IllegalArgumentException("недопустимая длина имени, допустимая длина 2-50 символов");
        }
        if (!name.matches("^[A-Za-zА-Яа-яЁё -]+$")) {
            throw new IllegalArgumentException("имя содержит недопустимые символы, допустимы: буквы (кир. и лат.), пробел и дефис");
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
            throw new IllegalArgumentException("недопустимая длина email, допустимая длина 6-254 символа");
        }
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("email содержит недопустимые символы, допустимы: a-z, 0-9, _, ., @, %, -");
        }
    }
}
