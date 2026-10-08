import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class PriorityQTest {
    @Test void sortsByWeightInsteadOfPayloadAndGrows() {
        PriorityQ<String, Double> q = new PriorityQ<>(0);
        q.insert("alpha", 20.0); q.insert("zulu", -1.0); q.insert("middle", 2.5);
        assertEquals(3, q.size());
        assertEquals("zulu", q.extract()); assertEquals("middle", q.extract()); assertEquals("alpha", q.extract());
        assertEquals(0, q.size()); assertThrows(NoSuchElementException.class, q::extract);
    }
    @Test void equalWeightsRetainAllItemsWithoutRequiringStableOrder() {
        PriorityQ<String, Integer> q = new PriorityQ<>(1);
        q.insert("A", 1); q.insert("B", 1); q.insert("C", 1);
        assertEquals(Set.of("A", "B", "C"), new HashSet<>(List.of(q.extract(), q.extract(), q.extract())));
        q.insert("reuse", 0); assertEquals("reuse", q.extract());
    }
}
