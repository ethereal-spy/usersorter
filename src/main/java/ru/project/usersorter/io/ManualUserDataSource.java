package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;
import ru.project.usersorter.validation.Validator;

import java.util.Objects;
import java.util.Scanner;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Ручной ввод пользователей с повторным запросом при ошибке.
 */
public class ManualUserDataSource implements UserDataSource {

    private final Scanner scanner;
    private final Consumer<String> output;

    /**
     * Создаёт источник для ручного ввода.
     *
     * @param scanner общий сканер консольного меню
     * @param output обработчик подсказок и сообщений об ошибках
     */
    public ManualUserDataSource(Scanner scanner, Consumer<String> output) {
        this.scanner = Objects.requireNonNull(scanner, "Не задан сканер");
        this.output = Objects.requireNonNull(output, "Не задан обработчик сообщений");
    }

    /**
     * {@inheritDoc}
     *
     * @throws CancellationException если пользователь ввёл {@code q} или ввод закончился
     */
    @Override
    public CustomList<User> load(int size) {
        return loadInto(size, new CustomList<>());
    }

    CustomList<User> loadInto(int size, CustomList<User> users) {
        return UserStreams.generate(size, this::readUser, users);
    }

    private User readUser() {
        return new User.Builder()
                .id(readField("ID", Integer::parseInt, Validator::validateId))
                .name(readField("Имя", Function.identity(), Validator::validateName))
                .email(readField("Email", Function.identity(), Validator::validateEmail))
                .build();
    }

    private <T> T readField(String label, Function<String, T> parse, Consumer<T> validate) {
        while (true) {
            output.accept(label + " (q для отмены)");
            if (!scanner.hasNextLine()) {
                throw new CancellationException("Ввод закончился");
            }
            String line = scanner.nextLine().strip();
            if ("q".equalsIgnoreCase(line)) {
                throw new CancellationException("Ввод отменён");
            }
            try {
                T value = parse.apply(line);
                validate.accept(value);
                return value;
            } catch (NumberFormatException e) {
                output.accept("Введите целое число от 1 до 1 000 000");
            } catch (IllegalArgumentException e) {
                output.accept(e.getMessage());
            }
        }
    }
}
