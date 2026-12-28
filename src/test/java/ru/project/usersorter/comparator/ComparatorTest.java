package ru.project.usersorter.comparator;

import org.junit.jupiter.api.Test;
import ru.project.usersorter.model.User;
import ru.project.usersorter.model.UserField;

import static org.junit.jupiter.api.Assertions.*;

public class ComparatorTest {
    private User createUser(int id, String name, String email) {
        return new User.Builder()
                .id(id)
                .name(name)
                .email(email)
                .build();
    }

    @Test
    void shouldCompareById() {
        User first = createUser(1, "Ivan", "ivan@mail.com");
        User second = createUser(2, "Anna", "anna@mail.com");

        assertTrue(UserComparators.BY_ID.compare(first, second) < 0);
    }

    @Test
    void shouldCompareByName() {
        User first = createUser(1, "Anna", "anna@mail.com");
        User second = createUser(2, "Ivan", "ivan@mail.com");

        assertTrue(UserComparators.BY_NAME.compare(first, second) < 0);
    }

    @Test
    void shouldCompareByEmail() {
        User first = createUser(1, "Ivan", "a@mail.com");
        User second = createUser(2, "Anna", "b@mail.com");

        assertTrue(UserComparators.BY_EMAIL.compare(first, second) < 0);
    }

    @Test
    void shouldThrowExceptionForNullField() {
        assertThrows(
                IllegalArgumentException.class,
                () -> UserComparators.by(null)
        );
    }

    @Test
    void shouldReturnCorrectComparatorByField() {
        assertSame(UserComparators.BY_ID,
                UserComparators.by(UserField.ID));

        assertSame(UserComparators.BY_NAME,
                UserComparators.by(UserField.NAME));

        assertSame(UserComparators.BY_EMAIL,
                UserComparators.by(UserField.EMAIL));
    }

    @Test
    void shouldReturnZeroForEqualValues() {
        User first = createUser(1, "Anna", "anna@mail.com");
        User second = createUser(2, "Anna", "anna@mail.com");

        assertEquals(0, UserComparators.BY_NAME.compare(first, second));
        assertEquals(0, UserComparators.BY_EMAIL.compare(first, second));

        User third = createUser(1, "Maria", "maria@mail.com");

        assertEquals(0, UserComparators.BY_ID.compare(first, third));
    }
}
