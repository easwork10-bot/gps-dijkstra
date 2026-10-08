import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class GraphTest {
    private Graph graph() {
        Graph g = new Graph();
        for (String name : List.of("A", "B", "C", "D", "isolated")) g.addVertex(name, 1, 0, 0);
        g.connectVertices("A", "B", 10);
        g.connectVertices("A", "C", 1);
        g.connectVertices("C", "B", 2);
        g.connectVertices("B", "D", 1);
        g.connectVertices("C", "D", 20);
        return g;
    }
    private Vertex vertex(Graph g, String name) {
        return g.getVertices().stream().filter(v -> name.equals(v.getName())).findFirst().orElseThrow();
    }
    @Test void shorterIndirectRouteUpdatesQueueAndPredecessors() {
        Graph g = graph();
        assertEquals(List.of("A", "C", "B", "D"), g.findShortestPath("A", "D"));
        assertEquals(4, vertex(g, "D").getDistance());
        assertSame(vertex(g, "B"), vertex(g, "D").getPredecessor());
        assertSame(vertex(g, "C"), vertex(g, "B").getPredecessor());
        assertSame(vertex(g, "A"), vertex(g, "C").getPredecessor());
        assertNull(vertex(g, "A").getPredecessor());
    }
    @Test void repeatedSearchResetsDistanceAndPredecessors() {
        Graph g = graph();
        g.findShortestPath("A", "D");
        assertEquals(List.of("D", "B", "C", "A"), g.findShortestPath("D", "A"));
        assertEquals(4, vertex(g, "A").getDistance());
        assertEquals(0, vertex(g, "D").getDistance());
        assertNull(vertex(g, "D").getPredecessor());
    }
    @Test void edgesAreBidirectionalButGlobalListContainsForwardEntries() {
        Graph g = new Graph();
        g.addVertex("A", 100, 10, 20); g.addVertex("B", 200, 30, 40);
        g.connectVertices("A", "B", 7);
        assertEquals(1, g.getEdges().size());
        Edge forward = g.getEdges().get(0);
        assertSame(vertex(g, "A"), forward.getFromVertex());
        assertSame(vertex(g, "B"), forward.getToVertex());
        assertEquals(7, forward.getWeight());
        assertEquals(List.of("B", "A"), g.findShortestPath("B", "A"));
        assertEquals(7, vertex(g, "A").getDistance());
        assertEquals(100, vertex(g, "A").getPopulation());
        assertEquals(10, vertex(g, "A").getLongitude());
        assertEquals(20, vertex(g, "A").getLatitude());
    }
    @Test void sameStartAndDestinationHasZeroDistance() {
        Graph g = graph();
        assertEquals(List.of("A"), g.findShortestPath("A", "A"));
        assertEquals(0, vertex(g, "A").getDistance());
    }
    @Test void unreachableDestinationCharacterizesOriginalBehavior() {
        Graph g = graph();
        // Legacy contract, not a claim that this singleton is a reachable route.
        assertEquals(List.of("isolated"), g.findShortestPath("A", "isolated"));
        assertEquals(Double.POSITIVE_INFINITY, vertex(g, "isolated").getDistance());
        assertNull(vertex(g, "isolated").getPredecessor());
    }
    @Test void missingEndpointsThrow() {
        Graph g = graph();
        assertThrows(NoSuchElementException.class, () -> g.findShortestPath("missing", "A"));
        assertThrows(NoSuchElementException.class, () -> g.findShortestPath("A", "missing"));
        assertThrows(NoSuchElementException.class, () -> g.setStartVertex("missing"));
    }
    @Test void zeroWeightAndCycleProduceFinitePredecessorChain() {
        Graph g = new Graph();
        for (String name : List.of("A", "B", "C")) g.addVertex(name, 0, 0, 0);
        g.connectVertices("A", "B", 0); g.connectVertices("B", "C", 2); g.connectVertices("A", "C", 5);
        assertEquals(List.of("A", "B", "C"), g.findShortestPath("A", "C"));
        assertEquals(2, vertex(g, "C").getDistance());
    }
}
