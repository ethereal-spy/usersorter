package ru.project.usersorter.sort;

import ru.project.usersorter.collection.CustomList;

import java.util.Comparator;

/**
 * Общий интерфейс стратегий сортировки коллекции.
 *
 * @param <T> тип элементов коллекции
 */
public interface SortStrategy<T> {

    /**
     * Сортирует переданную коллекцию на месте в порядке,
     * заданном компаратором.
     *
     * @param data коллекция для сортировки
     * @param comparator правило сравнения элементов
     * @throws IllegalArgumentException если коллекция или компаратор равны null
     */
    void sort(CustomList<T> data, Comparator<? super T> comparator);
}
