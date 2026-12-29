package ru.project.usersorter.sort;

import org.junit.jupiter.api.Test;
import ru.project.usersorter.collection.CustomList;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SortContextTest {

    @Test
    void executesSelectedSort() {
        CustomList<Integer> data = new CustomList<>();
        data.add(3);
        data.add(1);
        data.add(2);

        SortContext<Integer> context = new SortContext<>(new BubbleSort<>());
        context.execute(data, Comparator.naturalOrder());

        assertIterableEquals(List.of(1, 2, 3), data);
    }

    @Test
    void changesStrategyAndPassesOriginalArguments() {
        CustomList<Integer> data = new CustomList<>();
        data.add(0);
        Comparator<Integer> comparator = Comparator.naturalOrder();

        SortStrategy<Integer> first = (list, order) -> list.set(0, 1);
        SortStrategy<Integer> second = (list, order) -> {
            assertSame(data, list);
            assertSame(comparator, order);
            list.set(0, 2);
        };

        SortContext<Integer> context = new SortContext<>(first);
        context.execute(data, comparator);
        assertIterableEquals(List.of(1), data);

        context.setStrategy(second);
        context.execute(data, comparator);
        assertIterableEquals(List.of(2), data);
    }

    @Test
    void rejectsNullStrategy() {
        assertThrows(IllegalArgumentException.class, () -> new SortContext<Integer>(null));
        SortContext<Integer> context = new SortContext<>(new SelectionSort<>());
        assertThrows(IllegalArgumentException.class, () -> context.setStrategy(null));
    }
}
