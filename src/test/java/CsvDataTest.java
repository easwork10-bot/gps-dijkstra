import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CsvDataTest {
    @TempDir Path temp;
    @Test void parsesSwedishNamesAndDecimalCommas() throws Exception {
        Path vertices = temp.resolve("vertices.csv"), edges = temp.resolve("edges.csv");
        Files.writeString(vertices, "name;population;lon;lat\nGävle;100;17,14;60,67\nValbo;50;17,00;60,65\n", StandardCharsets.UTF_8);
        Files.writeString(edges, "from;to;metres\nGävle;Valbo;12,5\n", StandardCharsets.UTF_8);
        Graph g = new Graph(); g.readVertexFile(vertices.toString()); g.readEdgeFile(edges.toString());
        assertEquals(List.of("Gävle", "Valbo"), g.findShortestPath("Gävle", "Valbo"));
        assertEquals(17.14, g.getVertices().get(0).getLongitude());
        assertEquals(60.67, g.getVertices().get(0).getLatitude());
        assertEquals(12.5, g.getVertices().get(1).getDistance());
    }
    @Test void bundledDataLoadsAndProducesConnectedRoute() throws Exception {
        Graph g = new Graph(); g.readVertexFile("760_tatorter.csv"); g.readEdgeFile("edges_760_tatorter.csv");
        assertEquals(Files.readAllLines(Path.of("760_tatorter.csv")).size() - 1, g.getVertices().size());
        assertEquals(Files.readAllLines(Path.of("edges_760_tatorter.csv")).size() - 1, g.getEdges().size());
        List<String> route = g.findShortestPath("Gävle", "Valbo");
        assertEquals("Gävle", route.get(0)); assertEquals("Valbo", route.get(route.size() - 1));
        assertTrue(route.size() >= 2);
        Map<String, Vertex> byName = new HashMap<>(); for (Vertex v : g.getVertices()) byName.put(v.getName(), v);
        double sum = 0;
        for (int i = 1; i < route.size(); i++) {
            Vertex from = byName.get(route.get(i - 1)), to = byName.get(route.get(i));
            Edge edge = from.getEdges().stream().filter(e -> e.getToVertex() == to).findFirst().orElseThrow();
            sum += edge.getWeight(); assertSame(from, to.getPredecessor());
        }
        assertTrue(Double.isFinite(sum)); assertEquals(sum, byName.get("Valbo").getDistance(), 0.00001);
        System.out.println("Bundled dataset: " + g.getVertices().size() + " vertices, " + g.getEdges().size() + " edges; route " + route + "; metres " + sum);
    }
}
