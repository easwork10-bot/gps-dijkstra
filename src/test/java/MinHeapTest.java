import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class MinHeapTest {
    @Test void growsFromZeroAndOrdersNegativeAndDuplicateValues() {
        MinHeap<Integer> heap = new MinHeap<>(new Integer[0]);
        for (int n : new int[]{4, -2, 7, 4, 0, -9}) heap.insert(n);
        assertEquals(6, heap.size()); assertEquals(-9, heap.top()); assertEquals(6, heap.size());
        for (int n : new int[]{-9, -2, 0, 4, 4, 7}) assertEquals(n, heap.extract());
        assertTrue(heap.empty());
    }
    @Test void emptyOperationsThrowAndClearAllowsReuse() {
        MinHeap<Integer> heap = new MinHeap<>(new Integer[1]);
        assertThrows(NoSuchElementException.class, heap::extract);
        assertThrows(NoSuchElementException.class, heap::top);
        heap.insert(3); heap.insert(1); heap.clear();
        assertEquals(0, heap.size()); assertTrue(heap.empty());
        assertThrows(NoSuchElementException.class, heap::top);
        heap.insert(8); assertEquals(8, heap.extract());
    }
    @Test void deterministicMixedOperationsMatchReferenceQueue() {
        MinHeap<Integer> heap = new MinHeap<>(new Integer[2]);
        PriorityQueue<Integer> expected = new PriorityQueue<>();
        Random random = new Random(760);
        for (int i = 0; i < 1000; i++) {
            if (expected.isEmpty() || random.nextBoolean()) {
                int value = random.nextInt(200) - 100; heap.insert(value); expected.add(value);
            } else assertEquals(expected.remove(), heap.extract());
            assertEquals(expected.size(), heap.size());
            if (!expected.isEmpty()) assertEquals(expected.peek(), heap.top());
        }
        while (!expected.isEmpty()) assertEquals(expected.remove(), heap.extract());
    }
}
