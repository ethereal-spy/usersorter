package ru.project.usersorter.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class UserTest {
    @Test
    void shouldCreateUser() {
        User user = new User.Builder()
                .id(1)
                .name("Ivan")
                .email("ivan@mail.com")
                .build();

        assertNotNull(user);
        assertEquals(1, user.getId());
        assertEquals("Ivan", user.getName());
        assertEquals("ivan@mail.com", user.getEmail());
    }

    @Test
    void shouldBuildUserUsingFluentMethods() {
        User user = new User.Builder()
                .id(2)
                .name("Anna")
                .email("anna@mail.com")
                .build();

        assertEquals(2, user.getId());
        assertEquals("Anna", user.getName());
    }

    @Test
    void shouldCompareUsersCorrectly() {
        User first = new User.Builder()
                .id(1).name("Ivan").email("ivan@mail.com").build();

        User second = new User.Builder()
                .id(1).name("Ivan").email("ivan@mail.com").build();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldReturnCorrectToString() {
        User user = new User.Builder()
                .id(1)
                .name("Ivan")
                .email("ivan@mail.com")
                .build();

        assertEquals(
                "User{id=1, name='Ivan', email='ivan@mail.com'}",
                user.toString()
        );
    }
}

