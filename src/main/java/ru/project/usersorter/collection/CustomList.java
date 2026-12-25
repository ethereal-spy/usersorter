package ru.project.usersorter.collection;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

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

    private static final int INITIAL_CAPACITY = 16;

    private Object[] elements;
    private int size;

    /**
     * Создаёт пустую коллекцию.
     */
    public CustomList() {
        elements = new Object[INITIAL_CAPACITY];
    }

    /**
     * Добавляет элемент в конец коллекции. При нехватке места внутренний массив
     * увеличивается.
     *
     * @param item добавляемый элемент; допускается {@code null}
     */
    public void add(T item) {
        if (size == elements.length) {
            resize();
        }
        elements[size++] = item;
    }

    private void resize() {
        int capacity = elements.length;
        int newCapacity = capacity > Integer.MAX_VALUE / 2 ? Integer.MAX_VALUE : capacity * 2;
        elements = Arrays.copyOf(elements, newCapacity);
    }

    /**
     * Возвращает элемент по указанному индексу.
     *
     * @param index индекс элемента, от {@code 0} до {@code size() - 1}
     * @return элемент с указанным индексом
     * @throws IndexOutOfBoundsException если индекс отрицательный или не меньше {@code size()}
     */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        Objects.checkIndex(index, size);
        return (T) elements[index];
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
        T previous = get(index);
        elements[index] = item;
        return previous;
    }

    /**
     * Возвращает количество элементов в коллекции.
     *
     * @return текущий размер коллекции
     */
    public int size() {
        return size;
    }

    /**
     * Проверяет, пуста ли коллекция.
     *
     * @return {@code true}, если в коллекции нет ни одного элемента
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Удаляет все элементы коллекции. После вызова {@code size()} возвращает {@code 0}.
     */
    public void clear() {
        Arrays.fill(elements, 0, size, null);
        size = 0;
    }

    /**
     * Возвращает итератор по элементам коллекции в порядке добавления.
     *
     * @return итератор, поддерживающий {@code for-each}
     */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private int index;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("В коллекции больше нет элементов");
                }
                return get(index++);
            }
        };
    }

    /**
     * Возвращает последовательный поток элементов коллекции в порядке добавления.
     *
     * @return поток элементов коллекции
     */
    public Stream<T> stream() {
        return StreamSupport.stream(Spliterators.spliterator(iterator(), size, Spliterator.ORDERED), false);
    }
}
