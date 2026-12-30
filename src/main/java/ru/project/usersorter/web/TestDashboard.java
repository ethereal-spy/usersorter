package ru.project.usersorter.web;

import java.util.List;

/**
 * Источник состояния и запуска тестов для dev-панели «Тесты».
 *
 * <p>В обычном запуске приложения ({@code WebMain}) панель отключена:
 * {@link WebServer} создаётся без реализации этого интерфейса и не показывает
 * вкладку «Тесты». Для dev-запуска используется отдельная точка входа,
 * которая передаёт сюда запуск JUnit-тестов.</p>
 */
public interface TestDashboard {

    /**
     * Возвращает текущее состояние прогона тестов.
     *
     * @return неизменяемый снимок состояния
     */
    Snapshot snapshot();

    /**
     * Запускает прогон всех тестов в фоне. Если прогон уже идёт,
     * повторный вызов ничего не меняет.
     */
    void startRun();

    /**
     * Состояние прогона.
     */
    enum State {
        NEVER_RUN,
        RUNNING,
        FINISHED
    }

    /**
     * Статус отдельного теста.
     */
    enum Status {
        PENDING,
        RUNNING,
        PASSED,
        FAILED,
        SKIPPED
    }

    /**
     * Один тест (в том числе отдельный вызов параметризованного теста).
     *
     * @param id          уникальный идентификатор JUnit
     * @param name        служебное имя метода или вызова
     * @param displayName отображаемое имя
     * @param status      статус выполнения
     * @param durationMs  длительность в миллисекундах
     * @param message     сообщение об ошибке или причина пропуска
     */
    record TestCase(String id, String name, String displayName, Status status,
                    long durationMs, String message) {
    }

    /**
     * Группа тестов одного тестового класса.
     *
     * @param className   полное имя класса
     * @param displayName отображаемое имя класса
     * @param tests       тесты класса
     */
    record TestClass(String className, String displayName, List<TestCase> tests) {
        public TestClass {
            tests = List.copyOf(tests);
        }
    }

    /**
     * Снимок состояния панели тестов.
     *
     * @param state             состояние прогона
     * @param startedAtEpochMs  время старта последнего прогона
     * @param finishedAtEpochMs время завершения последнего прогона
     * @param total             всего тестов
     * @param passed            успешных
     * @param failed            проваленных
     * @param skipped           пропущенных
     * @param error             ошибка запуска/обнаружения тестов (пустая строка, если её нет)
     * @param classes           тестовые классы в порядке отображения
     */
    record Snapshot(State state, long startedAtEpochMs, long finishedAtEpochMs,
                    int total, int passed, int failed, int skipped,
                    String error, List<TestClass> classes) {
        public Snapshot {
            classes = List.copyOf(classes);
        }
    }
}
