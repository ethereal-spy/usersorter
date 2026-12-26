package ru.project.usersorter.sort.evenodd;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;
import ru.project.usersorter.sort.SortStrategy;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.ToIntFunction;

/**
 * Стратегия сортировки пользователей с учётом чётности ID.
 */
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
        this.inner = Objects.requireNonNull(inner, "Inner strategy cannot be null");
        this.extractor = Objects.requireNonNull(extractor, "Extractor cannot be null");
    }

    /**
     * Сортирует пользователей с чётными значениями выбранного поля,
     * сохраняя нечётные элементы на исходных позициях.
     *
     * @param data       коллекция пользователей
     * @param comparator компаратор для сортировки
     * @throws NullPointerException если коллекция, компаратор
     *                              или один из пользователей равен null
     */
    @Override
    public void sort(CustomList<User> data, Comparator<? super User> comparator) {

        Objects.requireNonNull(data, "Data collection cannot be null");
        Objects.requireNonNull(comparator, "Comparator cannot be null");

        for (User user : data) {
            Objects.requireNonNull(user, "User in collection cannot be null");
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