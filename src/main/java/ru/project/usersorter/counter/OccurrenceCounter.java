package ru.project.usersorter.counter;

import ru.project.usersorter.collection.CustomList;
import ru.project.usersorter.model.User;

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
        throw new UnsupportedOperationException("Not implemented yet");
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
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
