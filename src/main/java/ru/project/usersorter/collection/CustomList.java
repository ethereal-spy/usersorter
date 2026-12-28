package ru.project.usersorter.collection;

import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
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

    private Object[] elements;
    private int size;

    public CustomList() {
        elements = new Object[10];
        size = 0;
    }

    /**
     * Добавляет элемент в конец коллекции. При нехватке места внутренний массив
     * увеличивается.
     *
     * @param item добавляемый элемент; допускается {@code null}
     */
    public void add(T item) {
        if (size == elements.length) {
            int newCapacity = elements.length + elements.length / 2;
            elements = Arrays.copyOf(elements, newCapacity);
        }

        elements[size] = item;
        size++;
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
        checkIndex(index);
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
    @SuppressWarnings("unchecked")
    public T set(int index, T item) {
        checkIndex(index);

        T oldItem = (T) elements[index];
        elements[index] = item;

        return oldItem;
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
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }

        size = 0;
    }

    /**
     * Возвращает итератор по элементам коллекции в порядке добавления.
     *
     * @return итератор, поддерживающий {@code for-each}
     */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                return (T) elements[index++];
            }
        };
    }

    /**
     * Возвращает последовательный поток элементов коллекции в порядке добавления.
     *
     * @return поток элементов коллекции
     */
    public Stream<T> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Index: " + index + ", Size: " + size
            );
        }
    }
}
