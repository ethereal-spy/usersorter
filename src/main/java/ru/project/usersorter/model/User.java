package ru.project.usersorter.model;

import ru.project.usersorter.validation.Validator;

import java.util.Objects;

/**
 * Неизменяемый пользователь: id, name, email.
 * Создаётся через вложенный Builder.
 */

public class User {
    private final int id;
    private final String name;
    private final String email;

    private User(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    /**
     * Вложенный Builder. Валидация — в Validator.
     */

    public static class Builder {
        private int id;
        private String name;
        private String email;

        public Builder id(int id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        /**
         * Валидирует поля и создаёт User.
         *
         * @throws IllegalArgumentException если данные некорректны
         */

        public User build() {
            Validator.validateId(id);
            Validator.validateName(name);
            Validator.validateEmail(email);
            return new User(id, name, email);
        }
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if ((o == null) || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id && Objects.equals(name, user.name) && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, email);
    }

    @Override
    public String toString() {
        return ("User{" + "id=" + id + ", name='" + name + "', email='" + email + "'}");
    }
}
