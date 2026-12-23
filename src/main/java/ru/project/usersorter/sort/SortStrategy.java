package ru.project.usersorter.sort;

import ru.project.usersorter.collection.CustomList;
import java.util.Comparator;

public interface SortStrategy<T> {

    void sort(CustomList<T> data, Comparator<? super T> comparator);
}