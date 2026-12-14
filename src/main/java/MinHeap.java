import java.util.Arrays;
import java.util.NoSuchElementException;

public class MinHeap<T extends Comparable<T>> implements Heapish<T> {
    private T[] storage;
    private int size = 0;

    public MinHeap(T[] storage) {
        this.storage = storage;
    }

    public void insert(T data) {
        if (size >= storage.length) {
            storage = Arrays.copyOf(storage, size + 1);
        }
        int position = size++;
        while (position > 0) {
            int parent = (position - 1) / 2;
            if (data.compareTo(storage[parent]) >= 0) {
                break;
            }
            storage[position] = storage[parent];
            position = parent;
        }
        storage[position] = data;
    }

    public T extract() {
        if (size == 0) {
            throw new NoSuchElementException("Heap is empty.");
        }
        T result = storage[0];
        T data = storage[--size];
        int position = 0;
        while (true) {
            int leftChild = 2 * position + 1;
            if (leftChild >= size) {
                break;
            }
            int rightChild = leftChild + 1;
            int minChild =
                    (rightChild < size && storage[rightChild].compareTo(storage[leftChild]) < 0)
                            ? rightChild
                            : leftChild;
            if (data.compareTo(storage[minChild]) <= 0) {
                break;
            }
            storage[position] = storage[minChild];
            position = minChild;
        }
        storage[position] = data;
        return result;
    }

    public T top() {
        if (size == 0) {
            throw new NoSuchElementException("Heap is empty.");
        }
        return storage[0];
    }

    public void clear() {
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean empty() {
        return size == 0;
    }
}
