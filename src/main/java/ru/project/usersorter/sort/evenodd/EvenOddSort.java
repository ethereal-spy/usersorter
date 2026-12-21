package ru.project.usersorter.sort.evenodd;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;
import ru.project.usersorter.sort.SortStrategy;

import java.util.Comparator;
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
     * @param inner внутренняя стратегия сортировки
     * @param extractor функция получения числового значения пользователя
     */
    public EvenOddSort(
            SortStrategy<User> inner,
            ToIntFunction<User> extractor
    ) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Сортирует пользователей с чётными значениями выбранного поля,
     * сохраняя нечётные элементы на исходных позициях.
     *
     * @param data коллекция пользователей
     * @param comparator компаратор для сортировки
     */
    @Override
    public void sort(
            CustomList<User> data,
            Comparator<? super User> comparator
    ) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}