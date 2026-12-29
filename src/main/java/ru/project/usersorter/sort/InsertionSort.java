package ru.project.usersorter.sort;

import ru.project.usersorter.collection.CustomList;

import java.util.Comparator;

/**
 * Сортировка вставками: очередной элемент вставляется на нужную позицию
 * в уже отсортированной части коллекции.
 * Время: O(n²), в лучшем случае O(n). Дополнительная память: O(1).
 *
 * @param <T> тип элементов коллекции
 */
public class InsertionSort<T> implements SortStrategy<T> {

    @Override
    public void sort(CustomList<T> data, Comparator<? super T> comparator) {
        if (data == null || comparator == null) {
            throw new IllegalArgumentException("Коллекция и компаратор не могут быть null");
        }

        for (int i = 1; i < data.size(); i++) {
            T current = data.get(i);
            int j = i - 1;

            while (j >= 0 && comparator.compare(data.get(j), current) > 0) {
                data.set(j + 1, data.get(j));
                j--;
            }

            data.set(j + 1, current);
        }
    }
}
