package ru.project.usersorter.collection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class CustomListTest {

    private final CustomList<Integer> numbers = new CustomList<>();

    @Test
    void shouldStartEmpty() {
        assertTrue(numbers.isEmpty());
        assertEquals(0, numbers.size());
        assertFalse(numbers.iterator().hasNext());
        assertEquals(0, numbers.stream().count());
    }

    @Test
    void shouldKeepDuplicatesInInsertionOrder() {
        numbers.add(3);
        numbers.add(1);
        numbers.add(3);

        assertFalse(numbers.isEmpty());
        assertEquals(3, numbers.size());
        assertEquals(3, numbers.get(0));
        assertEquals(1, numbers.get(1));
        assertEquals(3, numbers.get(2));
    }

    @Test
    void shouldKeepAllItemsAfterRepeatedResizing() {
        int count = 10_000;
        for (int i = 0; i < count; i++) {
            numbers.add(i);
        }

        assertEquals(count, numbers.size());
        for (int i = 0; i < count; i++) {
            assertEquals(i, numbers.get(i));
        }
    }

    @Test
    void shouldReplaceItemAndReturnPreviousValue() {
        numbers.add(10);
        numbers.add(20);

        assertEquals(20, numbers.set(1, 30));
        assertEquals(10, numbers.get(0));
        assertEquals(30, numbers.get(1));
        assertEquals(2, numbers.size());
    }

    @Test
    void shouldAllowNull() {
        numbers.add(null);
        assertNull(numbers.get(0));
        assertNull(numbers.set(0, 7));
        assertEquals(7, numbers.set(0, null));
        assertNull(numbers.iterator().next());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1, 100})
    void shouldRejectInvalidIndexOnGet(int index) {
        numbers.add(10);
        IndexOutOfBoundsException error = assertThrows(IndexOutOfBoundsException.class,
                () -> numbers.get(index));
        assertTrue(error.getMessage().contains(String.valueOf(index)));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1, 100})
    void shouldRejectInvalidIndexOnSet(int index) {
        numbers.add(10);
        assertThrows(IndexOutOfBoundsException.class, () -> numbers.set(index, 20));
        assertEquals(10, numbers.get(0));
        assertEquals(1, numbers.size());
    }

    @Test
    void shouldSupportForEachInInsertionOrder() {
        numbers.add(7);
        numbers.add(2);
        numbers.add(4);

        StringBuilder result = new StringBuilder();
        for (int number : numbers) {
            result.append(number);
        }
        assertEquals("724", result.toString());
    }

    @Test
    void shouldKeepIteratorsIndependent() {
        numbers.add(4);
        numbers.add(9);
        Iterator<Integer> first = numbers.iterator();
        Iterator<Integer> second = numbers.iterator();

        assertEquals(4, first.next());
        assertEquals(9, first.next());
        assertFalse(first.hasNext());
        assertThrows(NoSuchElementException.class, first::next);
        assertEquals(4, second.next());
    }

    @Test
    void shouldStreamOnlyStoredItemsInOrder() {
        numbers.add(8);
        numbers.add(3);
        numbers.add(2);

        assertEquals(List.of(8, 2), numbers.stream().filter(n -> n % 2 == 0).toList());
        assertEquals(13, numbers.stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void shouldSupportReuseAfterClear() {
        numbers.add(1);
        numbers.add(2);
        numbers.clear();

        assertTrue(numbers.isEmpty());
        assertFalse(numbers.iterator().hasNext());
        assertThrows(IndexOutOfBoundsException.class, () -> numbers.get(0));
        numbers.add(9);
        assertEquals(List.of(9), numbers.stream().toList());
    }
}
