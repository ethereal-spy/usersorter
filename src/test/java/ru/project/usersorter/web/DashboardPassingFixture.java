package ru.project.usersorter.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Мини-набор проходящих тестов для проверки {@link JUnitTestDashboard}.
 *
 * <p>Имя класса не заканчивается на {@code Test}, поэтому Maven Surefire
 * и панель тестов по умолчанию его не запускают; тесты выбирают его явно
 * через селектор класса.</p>
 */
class DashboardPassingFixture {

    @Test
    void shouldAdd() {
        assertEquals(4, 2 + 2);
    }

    @Test
    void shouldConcatenate() {
        assertEquals("ab", "a" + "b");
    }

    @ParameterizedTest(name = "значение {0}")
    @ValueSource(ints = {1, 2})
    void shouldBePositive(int value) {
        assertTrue(value > 0);
    }
}
