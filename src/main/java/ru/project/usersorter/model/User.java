package ru.project.usersorter.model;

public class User {
    private final int id;
    private final String name;
    private final String email;

    public User(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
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
