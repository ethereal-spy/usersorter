package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;
/**
 * Класс для дозаписи результатов сортировки в файл.
 */
public class FileAppender {

    /**
     * Добавляет результаты сортировки в конец файла.
     *
     * @param filePath  путь к файлу
     * @param users     коллекция пользователей
     * @param algorithm название алгоритма сортировки
     * @param field     поле сортировки
     * @param mode      режим сортировки
     * @throws IOException если произошла ошибка записи
     * @throws NullPointerException если один из параметров
     * или пользователь в коллекции равен null
     */
    public void append(
            Path filePath,
            CustomList<User> users,
            String algorithm,
            String field,
            String mode
    ) throws IOException {

        Objects.requireNonNull(filePath, "File path cannot be null");
        Objects.requireNonNull(users, "Users collection cannot be null");
        Objects.requireNonNull(algorithm, "Algorithm cannot be null");
        Objects.requireNonNull(field, "Field cannot be null");
        Objects.requireNonNull(mode, "Mode cannot be null");

        for (User user : users){
            Objects.requireNonNull(user, "User in collection cannot be null");
        }

        String header = "# algorithm=" + algorithm
                + ";field=" + field
                + ";mode=" + mode
                + ";size=" + users.size();

        Path parent = filePath.getParent();

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(
                    filePath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {

                writer.write(header);
                writer.newLine();

                for (User user : users) {
                    writer.write(user.getId() + ";");
                    writer.write(user.getName() + ";");
                    writer.write(user.getEmail());
                    writer.newLine();
                }

                writer.newLine();
            }

        } catch (IOException e) {

            String reason;

            if (e instanceof AccessDeniedException) {
                reason = "Недостаточно прав для записи в файл или создания папки.";

            } else if (e instanceof NoSuchFileException) {
                reason = "Не удалось найти указанный путь. Проверьте путь к файлу.";

            } else if (e instanceof FileAlreadyExistsException) {
                reason = "По указанному пути уже существует объект, "
                        + "мешающий созданию файла или папки.";

            } else if (e instanceof FileSystemException) {
                FileSystemException exception = (FileSystemException) e;

                reason = exception.getReason() != null
                        ? "Ошибка файловой системы: " + exception.getReason()
                        : "Возникла ошибка при работе с файловой системой.";

            } else {
                reason = e.getMessage() != null
                        ? "Дополнительная информация: " + e.getMessage()
                        : "Система не предоставила подробностей ошибки.";
            }

            throw new IOException(
                    "Не удалось сохранить результаты сортировки в файл: "
                            + filePath
                            + ". Причина: "
                            + reason,
                    e
            );
        }
    }
}
