package ru.project.usersorter;

import ru.project.usersorter.model.User;
import ru.project.usersorter.sort.BubbleSort;
import ru.project.usersorter.sort.InsertionSort;
import ru.project.usersorter.sort.SelectionSort;
import ru.project.usersorter.sort.SortStrategy;
import ru.project.usersorter.ui.ConsoleMenu;

import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Точка входа консольного приложения User Sorter.
 * Собирает зависимости (алгоритмы сортировки, консольное меню)
 * и запускает цикл меню.
 */

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        PrintStream out = System.out;

        Map<String, SortStrategy<User>> algorithms = new LinkedHashMap<>();
        algorithms.put("Пузырьковая", new BubbleSort<>());
        algorithms.put("Вставками", new InsertionSort<>());
        algorithms.put("Выбором", new SelectionSort<>());

        ConsoleMenu menu = new ConsoleMenu(scanner, out, algorithms);
        menu.run();
    }
}

