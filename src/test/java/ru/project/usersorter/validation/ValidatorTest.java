package ru.project.usersorter.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ValidatorTest {

    @Test
    void shouldAcceptValidId() {
        assertDoesNotThrow(() -> Validator.validateId(1));
        assertDoesNotThrow(() -> Validator.validateId(1000000));
    }

    @Test
    void shouldRejectInvalidId() {
        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateId(0));

        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateId(1000001));
    }

    @Test
    void shouldAcceptValidName() {
        assertDoesNotThrow(() -> Validator.validateName("Ivan"));
        assertDoesNotThrow(() -> Validator.validateName("Анна-Мария"));
    }

    @Test
    void shouldRejectInvalidName() {
        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateName(null));

        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateName("Ivan123"));

        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateName(" "));

        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateName("---"));

        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateName(" - "));
    }

    @Test
    void shouldAcceptValidEmail() {
        assertDoesNotThrow(() -> Validator.validateEmail("ivan@mail.com"));
    }

    @Test
    void shouldRejectInvalidEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateEmail(null));

        assertThrows(IllegalArgumentException.class,
                () -> Validator.validateEmail("invalid-email"));
    }
}

