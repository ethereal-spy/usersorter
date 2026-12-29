package ru.project.usersorter.counter;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Многопоточный подсчёт вхождений пользователя в коллекцию.
 *
 * <p>Коллекция делится на {@code threads} частей, каждая часть обрабатывается
 * в отдельном потоке, результаты суммируются. Сравнение выполняется через
 * {@link User#equals(Object)}, то есть по всем трём полям.</p>
 *
 * <p>Класс не хранит изменяемого состояния между вызовами и может
 * использоваться из нескольких потоков одновременно.</p>
 */
public final class OccurrenceCounter {

    /**
     * Считает количество элементов коллекции, равных {@code target}.
     *
     * <p>Если {@code threads} больше размера коллекции, число потоков
     * уменьшается до размера коллекции. Для пустой коллекции возвращается
     * {@code 0}.</p>
     *
     * @param data    коллекция для поиска, не {@code null}
     * @param target  искомый пользователь, не {@code null}
     * @param threads количество потоков, не меньше 1
     * @return количество вхождений {@code target} в {@code data}
     * @throws IllegalArgumentException если {@code data} или {@code target}
     *                                  равны {@code null}, либо
     *                                  {@code threads < 1}
     */
    public long count(CustomList<User> data, User target, int threads) {
        validate(data, target, threads);

        int size = data.size();
        if (size == 0) {
            return 0;
        }

        int threadsCount = Math.min(threads, size);
        ExecutorService executor = Executors.newFixedThreadPool(threadsCount);

        try {
            List<Future<Long>> futures = new ArrayList<>(threadsCount);

            for (int i = 0; i < threadsCount; i++) {
                int from = (int) ((long) i * size / threadsCount);
                int to = (int) ((long) (i + 1) * size / threadsCount);

                futures.add(executor.submit(() -> {
                    long found = 0;
                    for (int j = from; j < to; j++) {
                        if (target.equals(data.get(j))) {
                            found++;
                        }
                    }
                    return found;
                }));
            }

            long total = 0;
            for (Future<Long> future : futures) {
                total += future.get();
            }
            return total;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Подсчёт вхождений был прерван", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Ошибка при подсчёте вхождений", e.getCause());
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Считает вхождения и печатает результат в консоль в формате
     * {@code Пользователь <target> встречается <N> раз(а)}.
     *
     * @param data    коллекция для поиска, не {@code null}
     * @param target  искомый пользователь, не {@code null}
     * @param threads количество потоков, не меньше 1
     * @throws IllegalArgumentException если {@code data} или {@code target}
     *                                  равны {@code null}, либо
     *                                  {@code threads < 1}
     */
    public void countAndPrint(CustomList<User> data, User target, int threads) {
        long total = count(data, target, threads);

        System.out.println("Пользователь " + target + " встречается " + total + " раз(а)");
    }

    private void validate(CustomList<User> data, User target, int threads) {
        if (data == null) {
            throw new IllegalArgumentException("Коллекция не может быть null");
        }

        if (target == null) {
            throw new IllegalArgumentException("Искомый пользователь не может быть null");
        }

        if (threads < 1) {
            throw new IllegalArgumentException("Количество потоков должно быть не меньше 1");
        }
    }

}
