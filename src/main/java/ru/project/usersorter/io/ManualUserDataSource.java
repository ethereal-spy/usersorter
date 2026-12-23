package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.util.Scanner;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;

/**
 * Ручной ввод пользователей с повторным запросом при ошибке.
 */
public class ManualUserDataSource implements UserDataSource {

    /**
     * Создаёт источник для ручного ввода.
     *
     * @param scanner общий сканер консольного меню
     * @param output обработчик подсказок и сообщений об ошибках
     */
    public ManualUserDataSource(Scanner scanner, Consumer<String> output) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * {@inheritDoc}
     *
     * @throws CancellationException если пользователь ввёл {@code q} для отмены
     */
    @Override
    public CustomList<User> load(int size) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
