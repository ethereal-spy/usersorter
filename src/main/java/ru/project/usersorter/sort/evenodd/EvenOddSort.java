package ru.project.usersorter.sort.evenodd;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;
import ru.project.usersorter.sort.SortStrategy;

import java.util.Comparator;
import java.util.function.ToIntFunction;

public class EvenOddSort implements SortStrategy<User> {

    private final SortStrategy<User> inner;
    private final ToIntFunction<User> extractor;

   
    public EvenOddSort(
            SortStrategy<User> inner,
            ToIntFunction<User> extractor
    ) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    
    @Override
    public void sort(
            CustomList<User> data,
            Comparator<? super User> comparator
    ) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
