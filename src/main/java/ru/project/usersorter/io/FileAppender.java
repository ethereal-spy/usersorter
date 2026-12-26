package ru.project.usersorter.io;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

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
     */
    public void append(
            Path filePath,
            CustomList<User> users,
            String algorithm,
            String field,
            String mode
    ) throws IOException {

        String header = "# algorithm=" + algorithm
                + ";field=" + field
                + ";mode=" + mode
                + ";size=" + users.size();

        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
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
    }
}