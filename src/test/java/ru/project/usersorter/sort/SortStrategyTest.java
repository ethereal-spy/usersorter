package ru.project.usersorter.sort;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.comparator.UserComparators;
import ru.project.usersorter.model.User;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SortStrategyTest {

    static Stream<Arguments> integerStrategies() {
        return Stream.of(
                Arguments.of(Named.of("BubbleSort", new BubbleSort<Integer>())),
                Arguments.of(Named.of("InsertionSort", new InsertionSort<Integer>())),
                Arguments.of(Named.of("SelectionSort", new SelectionSort<Integer>()))
        );
    }

    static Stream<Arguments> userStrategies() {
        return Stream.of(
                Arguments.of(Named.of("BubbleSort", new BubbleSort<User>())),
                Arguments.of(Named.of("InsertionSort", new InsertionSort<User>())),
                Arguments.of(Named.of("SelectionSort", new SelectionSort<User>()))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void sortsEmptyList(SortStrategy<Integer> strategy) {
        checkOrder(strategy, List.of(), customList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void sortsSingleElement(SortStrategy<Integer> strategy) {
        checkOrder(strategy, List.of(7), customList(7));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void sortsTwoElements(SortStrategy<Integer> strategy) {
        checkOrder(strategy, List.of(1, 2), customList(2, 1));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void keepsSortedList(SortStrategy<Integer> strategy) {
        checkOrder(strategy, List.of(1, 2, 3, 4), customList(1, 2, 3, 4));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void sortsReverseList(SortStrategy<Integer> strategy) {
        checkOrder(strategy, List.of(1, 2, 3, 4), customList(4, 3, 2, 1));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void keepsEqualElements(SortStrategy<Integer> strategy) {
        checkOrder(strategy, List.of(5, 5, 5), customList(5, 5, 5));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void sortsDuplicatesAndNegativeNumbers(SortStrategy<Integer> strategy) {
        checkOrder(strategy, List.of(-3, -1, -1, 0, 4, 4),
                customList(4, -1, 0, -3, 4, -1));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void acceptsReverseComparator(SortStrategy<Integer> strategy) {
        CustomList<Integer> data = customList(2, 4, 1, 3);
        strategy.sort(data, Comparator.reverseOrder());
        assertIterableEquals(List.of(4, 3, 2, 1), data);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void rejectsNullArguments(SortStrategy<Integer> strategy) {
        assertThrows(IllegalArgumentException.class, () -> strategy.sort(customList(2, 1), null));
        assertThrows(IllegalArgumentException.class, () -> strategy.sort(customList(), null));
        assertThrows(IllegalArgumentException.class, () -> strategy.sort(null, Comparator.naturalOrder()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("integerStrategies")
    void sortsThousandElements(SortStrategy<Integer> strategy) {
        CustomList<Integer> data = new CustomList<>();
        for (int i = 0; i < 1000; i++) {
            data.add((i * 37) % 1000);
        }

        strategy.sort(data, Comparator.naturalOrder());

        assertEquals(1000, data.size());
        for (int i = 0; i < data.size(); i++) {
            assertEquals(Integer.valueOf(i), data.get(i));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("userStrategies")
    void sortsUsersByAllThreeFields(SortStrategy<User> strategy) {
        User anna = user(3, "Anna", "m@example.com");
        User boris = user(1, "Boris", "z@example.com");
        User viktor = user(2, "Viktor", "a@example.com");
        CustomList<User> data = customList(anna, viktor, boris);

        strategy.sort(data, UserComparators.BY_ID);
        assertIterableEquals(List.of(boris, viktor, anna), data);

        strategy.sort(data, UserComparators.BY_NAME);
        assertIterableEquals(List.of(anna, boris, viktor), data);

        strategy.sort(data, UserComparators.BY_EMAIL);
        assertIterableEquals(List.of(viktor, anna, boris), data);
    }

    private static void checkOrder(SortStrategy<Integer> strategy, List<Integer> expected,
                                   CustomList<Integer> data) {
        strategy.sort(data, Comparator.naturalOrder());
        assertIterableEquals(expected, data);
    }

    private static User user(int id, String name, String email) {
        return new User.Builder().id(id).name(name).email(email).build();
    }

    @SafeVarargs
    private static <T> CustomList<T> customList(T... elements) {
        CustomList<T> data = new CustomList<>();
        for (T element : elements) {
            data.add(element);
        }
        return data;
    }
}
