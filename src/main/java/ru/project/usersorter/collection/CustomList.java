package ru.project.usersorter.collection;

import java.util.Iterator;
import java.util.stream.Stream;

/**
 * Кастомная динамическая коллекция на массиве.
 *
 * <p>Заменяет {@code ArrayList} в основном сценарии приложения: хранит элементы
 * в порядке добавления, поддерживает рост внутреннего массива, обход через
 * {@code for-each} и работу со Stream API.</p>
 *
 * <p>Коллекция допускает хранение {@code null}. Не является потокобезопасной.</p>
 *
 * @param <T> тип хранимых элементов
 */
public class CustomList<T> implements Iterable<T> {

    /**
     * Добавляет элемент в конец коллекции. При нехватке места внутренний массив
     * увеличивается.
     *
     * @param item добавляемый элемент; допускается {@code null}
     */
    public void add(T item) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Возвращает элемент по указанному индексу.
     *
     * @param index индекс элемента, от {@code 0} до {@code size() - 1}
     * @return элемент с указанным индексом
     * @throws IndexOutOfBoundsException если индекс отрицательный или не меньше {@code size()}
     */
    public T get(int index) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Заменяет элемент по указанному индексу.
     *
     * @param index индекс заменяемого элемента, от {@code 0} до {@code size() - 1}
     * @param item  новый элемент; допускается {@code null}
     * @return элемент, который находился по этому индексу до замены
     * @throws IndexOutOfBoundsException если индекс отрицательный или не меньше {@code size()}
     */
    public T set(int index, T item) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Возвращает количество элементов в коллекции.
     *
     * @return текущий размер коллекции
     */
    public int size() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Проверяет, пуста ли коллекция.
     *
     * @return {@code true}, если в коллекции нет ни одного элемента
     */
    public boolean isEmpty() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Удаляет все элементы коллекции. После вызова {@code size()} возвращает {@code 0}.
     */
    public void clear() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Возвращает итератор по элементам коллекции в порядке добавления.
     *
     * @return итератор, поддерживающий {@code for-each}
     */
    @Override
    public Iterator<T> iterator() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Возвращает последовательный поток элементов коллекции в порядке добавления.
     *
     * @return поток элементов коллекции
     */
    public Stream<T> stream() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
