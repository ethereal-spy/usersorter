package ru.project.usersorter.sort.evenodd;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;
import ru.project.usersorter.sort.SortStrategy;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.ToIntFunction;

public class EvenOddSort implements SortStrategy<User> {

    private final SortStrategy<User> inner;
    private final ToIntFunction<User> extractor;

    /**
     * Создаёт обёртку над выбранной стратегией сортировки.
     *
     * @param inner     внутренняя стратегия сортировки
     * @param extractor функция получения числового значения пользователя
     */
    public EvenOddSort(SortStrategy<User> inner, ToIntFunction<User> extractor) {
        this.inner = Objects.requireNonNull(inner, "Внутренняя стратегия сортировки не может быть null");
        this.extractor = Objects.requireNonNull(extractor, "Функция получения значения не может быть null");
    }

    /**
     * Сортирует пользователей с чётными значениями выбранного поля,
     * сохраняя нечётные элементы на исходных позициях.
     *
     * @param data       коллекция пользователей
     * @param comparator компаратор для сортировки
     * @throws IllegalArgumentException если коллекция, компаратор
     *                                  или один из пользователей равен null
     */
    @Override
    public void sort(CustomList<User> data, Comparator<? super User> comparator) {

        if (data == null) {
            throw new IllegalArgumentException("Коллекция пользователей не может быть null");
        }

        if (comparator == null) {
            throw new IllegalArgumentException("Компаратор не может быть null");
        }

        for (User user : data) {
            if (user == null) {
                throw new IllegalArgumentException("Пользователь в коллекции не может быть null");
            }
        }

        if (data.size() < 2) {
            return;
        }
        CustomList<User> evenUsers = new CustomList<>();

        for (User user : data) {
            int id = extractor.applyAsInt(user);
            if (id % 2 == 0) {
                evenUsers.add(user);
            }
        }

        if (evenUsers.size() < 2) {
            return;
        }

        inner.sort(evenUsers, comparator);
        int evenIndex = 0;

        for (int i = 0; i < data.size(); i++) {
            if (extractor.applyAsInt(data.get(i)) % 2 == 0) {
                data.set(i, evenUsers.get(evenIndex));
                evenIndex++;
            }
        }

    }
}
