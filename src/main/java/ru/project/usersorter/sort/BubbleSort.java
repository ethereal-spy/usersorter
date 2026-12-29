package ru.project.usersorter.sort;

import ru.project.usersorter.collection.CustomList;

import java.util.Comparator;

/**
 * Пузырьковая сортировка: соседние элементы меняются местами,
 * если они расположены в неправильном порядке.
 * Время: O(n²), в лучшем случае O(n). Дополнительная память: O(1).
 *
 * @param <T> тип элементов коллекции
 */
public class BubbleSort<T> implements SortStrategy<T> {

    @Override
    public void sort(CustomList<T> data, Comparator<? super T> comparator) {
        if (data == null || comparator == null) {
            throw new IllegalArgumentException("Коллекция и компаратор не могут быть null");
        }

        for (int i = 0; i < data.size() - 1; i++) {
            boolean swapped = false;

            for (int j = 0; j < data.size() - 1 - i; j++) {
                if (comparator.compare(data.get(j), data.get(j + 1)) > 0) {
                    T temp = data.get(j);
                    data.set(j, data.get(j + 1));
                    data.set(j + 1, temp);
                    swapped = true;
                }
            }

            if (!swapped) {
                break;
            }
        }
    }
}
