package ru.project.usersorter.collection;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomListTest {

    @Test
    void shouldAddElementsAndReturnSize() {
        CustomList<String> list = new CustomList<>();

        list.add("A");
        list.add("B");

        assertEquals(2, list.size());
        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
    }

    @Test
    void shouldIncreaseCapacity() {
        CustomList<Integer> list = new CustomList<>();

        for (int i = 0; i < 20; i++) {
            list.add(i);
        }

        assertEquals(20, list.size());
        assertEquals(19, list.get(19));
    }

    @Test
    void shouldSetElementAndReturnOldValue() {
        CustomList<String> list = new CustomList<>();
        list.add("Old");

        String oldValue = list.set(0, "New");

        assertEquals("Old", oldValue);
        assertEquals("New", list.get(0));
    }

    @Test
    void shouldThrowExceptionForInvalidIndex() {
        CustomList<String> list = new CustomList<>();
        list.add("A");

        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
    }

    @Test
    void shouldSupportForEach() {
        CustomList<Integer> list = new CustomList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        int sum = 0;

        for (int number : list) {
            sum += number;
        }

        assertEquals(6, sum);
    }

    @Test
    void shouldSupportStream() {
        CustomList<Integer> list = new CustomList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        assertEquals(6, list.stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void shouldClearCollection() {
        CustomList<String> list = new CustomList<>();
        list.add("A");
        list.add("B");

        list.clear();

        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    void shouldAllowNull() {
        CustomList<String> list = new CustomList<>();
        list.add(null);

        assertNull(list.get(0));
        assertEquals(1, list.size());
    }
}