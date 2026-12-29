package ru.project.usersorter.sort;

import ru.project.usersorter.collection.CustomList;

import java.util.Comparator;

/**
 * Сортировка выбором: на каждом шаге ищется минимальный (по компаратору)
 * элемент неотсортированной части и ставится на текущую позицию.
 * Время: O(n²) во всех случаях. Дополнительная память: O(1).
 *
 * @param <T> тип элементов коллекции
 */
public class SelectionSort<T> implements SortStrategy<T> {

    @Override
    public void sort(CustomList<T> data, Comparator<? super T> comparator) {
        if (data == null || comparator == null) {
            throw new IllegalArgumentException("Коллекция и компаратор не могут быть null");
        }

        for (int i = 0; i < data.size() - 1; i++) {
            int minIndex = i;

            for (int j = i + 1; j < data.size(); j++) {
                if (comparator.compare(data.get(j), data.get(minIndex)) < 0) {
                    minIndex = j;
                }
            }

            if (minIndex != i) {
                T temp = data.get(i);
                data.set(i, data.get(minIndex));
                data.set(minIndex, temp);
            }
        }
    }
}
