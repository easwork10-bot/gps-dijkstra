import java.lang.reflect.Array;

public class PriorityQ<DATA, WEIGHT extends Comparable<WEIGHT>> {
    private final Heapish<Node> heap;

    public PriorityQ(int capacity) {
        @SuppressWarnings("unchecked")
        Node[] array = (Node[]) Array.newInstance(Node.class, capacity);
        heap = new MinHeap<>(array);
    }

    public int size() {
        return heap.size();
    }

    public void insert(DATA data, WEIGHT weight) {
        heap.insert(new Node(data, weight));
    }

    public DATA extract() {
        return heap.extract().getData();
    }

    private class Node implements Comparable<Node> {
        private final DATA data;
        private final WEIGHT weight;

        public Node(DATA data, WEIGHT weight) {
            this.data = data;
            this.weight = weight;
        }

        public DATA getData() {
            return data;
        }

        public WEIGHT getWeight() {
            return weight;
        }

        @Override
        public int compareTo(Node other) {
            return getWeight().compareTo(other.weight);
        }
    }
}
