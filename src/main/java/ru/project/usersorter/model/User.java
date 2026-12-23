package ru.project.usersorter.model;

public class User {
    private final int id;
    private final String name;
    private final String email;

    private User(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public static class Builder {
        private int id;
        private String name;
        private String email;

        public Builder id(int id) {
            throw new UnsupportedOperationException("not implemented yet");
        }

        public Builder name(String name) {
            throw new UnsupportedOperationException("not implemented yet");
        }

        public Builder email(String email) {
            throw new UnsupportedOperationException("not implemented yet");
        }

        public User build() {
            throw new UnsupportedOperationException("not implemented yet");
        }
    }

    public int getId() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    public String getName() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    public String getEmail() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("not implemented yet");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
