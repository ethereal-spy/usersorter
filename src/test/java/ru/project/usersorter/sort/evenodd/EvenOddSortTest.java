package ru.project.usersorter.sort.evenodd;

import org.junit.jupiter.api.Test;
import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;
import ru.project.usersorter.sort.BubbleSort;
import ru.project.usersorter.sort.InsertionSort;
import ru.project.usersorter.sort.SelectionSort;
import ru.project.usersorter.sort.SortStrategy;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class EvenOddSortTest {

    @Test
    void shouldWorkWithBubbleSort() {
        assertEvenOddSort(new BubbleSort<>());
    }

    @Test
    void shouldWorkWithInsertionSort() {
        assertEvenOddSort(new InsertionSort<>());
    }

    @Test
    void shouldWorkWithSelectionSort() {
        assertEvenOddSort(new SelectionSort<>());
    }

    @Test
    void shouldHandleEmptyCollection(){

        CustomList<User> users = new CustomList<>();

        EvenOddSort evenOddSort = new EvenOddSort(new BubbleSort<>(),User::getId);

        evenOddSort.sort(users,Comparator.comparingInt(User::getId));

        assertEquals(0, users.size());

    }

    @Test
    void shouldSortAllEvenIds(){

        CustomList<User> users = new CustomList<>();

        users.add(createUser(8));
        users.add(createUser(6));
        users.add(createUser(2));
        users.add(createUser(4));

        EvenOddSort evenOddSort = new EvenOddSort(new BubbleSort<>(),User::getId);
        evenOddSort.sort(users,Comparator.comparing(User::getId));

        assertEquals(2,users.get(0).getId());
        assertEquals(4,users.get(1).getId());
        assertEquals(6,users.get(2).getId());
        assertEquals(8,users.get(3).getId());

    }

    @Test
    void shouldKeepAllOddIdsInPlace(){

        CustomList<User> users = new CustomList<>();

        users.add(createUser(5));
        users.add(createUser(3));
        users.add(createUser(7));
        users.add(createUser(1));

        EvenOddSort evenOddSort = new EvenOddSort(new BubbleSort<>(),User::getId);
        evenOddSort.sort(users,Comparator.comparing(User::getId));

        assertEquals(4, users.size());

        assertEquals(5, users.get(0).getId());
        assertEquals(3, users.get(1).getId());
        assertEquals(7, users.get(2).getId());
        assertEquals(1, users.get(3).getId());

    }

    @Test
    void shouldHandleSingleUser(){

        CustomList<User> users = new CustomList<>();

        users.add(createUser(5));

        EvenOddSort evenOddSort = new EvenOddSort(new BubbleSort<>(),User::getId);
        evenOddSort.sort(users,Comparator.comparing(User::getId));

        assertEquals(1, users.size());

        assertEquals(5, users.get(0).getId());

    }

    @Test
    void shouldThrowExceptionWhenCollectionIsNull(){

        EvenOddSort evenOddSort = new EvenOddSort(new BubbleSort<>(),User::getId);

        assertThrows(IllegalArgumentException.class, () -> {
            evenOddSort.sort(null,Comparator.comparing(User::getId));
        });
    }

    @Test
    void shouldThrowExceptionWhenCollectionContainsNull(){

        CustomList<User> users = new CustomList<>();

        users.add(createUser(3));
        users.add(null);

        EvenOddSort evenOddSort = new EvenOddSort(new BubbleSort<>(),User::getId);

        assertThrows(IllegalArgumentException.class, () -> {
            evenOddSort.sort(users,Comparator.comparing(User::getId));
        });

    }

    @Test
    void shouldThrowExceptionWhenComparatorIsNull(){

        CustomList<User> users = new CustomList<>();

        users.add(createUser(3));
        users.add(createUser(8));
        users.add(createUser(2));


        EvenOddSort evenOddSort = new EvenOddSort(new BubbleSort<>(),User::getId);

        assertThrows(IllegalArgumentException.class, () -> {
            evenOddSort.sort(users,null);
        });

    }

    private User createUser(int id) {
        return new User.Builder()
                .id(id)
                .name("Test User")
                .email("user" + id + "@test.com")
                .build();
    }

    private void assertEvenOddSort(SortStrategy<User> strategy) {

            CustomList<User> users = new CustomList<>();

            users.add(createUser(5));
            users.add(createUser(8));
            users.add(createUser(3));
            users.add(createUser(2));
            users.add(createUser(7));
            users.add(createUser(4));

            EvenOddSort evenOddSort = new EvenOddSort(strategy, User::getId);

            evenOddSort.sort(users, Comparator.comparingInt(User::getId));

            assertEquals(5, users.get(0).getId());
            assertEquals(2, users.get(1).getId());
            assertEquals(3, users.get(2).getId());
            assertEquals(4, users.get(3).getId());
            assertEquals(7, users.get(4).getId());
            assertEquals(8, users.get(5).getId());

    }

}
