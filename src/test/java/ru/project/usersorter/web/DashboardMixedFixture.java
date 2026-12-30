package ru.project.usersorter.web;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Мини-набор со смешанными результатами (успех, ошибка, пропуск)
 * для проверки {@link JUnitTestDashboard}.
 *
 * <p>Имя класса не заканчивается на {@code Test}, поэтому Maven Surefire
 * и панель тестов по умолчанию его не запускают; тесты выбирают его явно
 * через селектор класса.</p>
 */
class DashboardMixedFixture {

    @Test
    void shouldPass() {
        assertEquals(3, 1 + 2);
    }

    @Test
    void shouldFailWithMessage() {
        assertEquals(5, 2 + 2, "два плюс два");
    }

    @Test
    @Disabled("пока отключён")
    void shouldBeSkipped() {
        // намеренно пустой тест
    }
}
