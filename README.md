# GPS / Dijkstra

A Java Swing application for exploring shortest paths between Swedish towns. It reads a graph from two CSV files, calculates routes with Dijkstra's algorithm, and shows locations and predecessor paths on an interactive map panel.

## Features

- Load town coordinates, populations and weighted connections from bundled CSV files.
- Calculate and print a shortest path, including cumulative distance.
- Select locations and inspect paths in a Swing window; rotate or reset the map with the controls described in the Help menu.
- Exercise separately implemented heap and priority-queue data structures.

## Technologies and architecture

Java 11, Swing, Maven and JUnit 5. There are no external runtime dependencies. `DemoApp` loads the datasets and owns the window. `Graph` stores vertices by name and in a list; each `Vertex` has an adjacency list of weighted `Edge` objects. Each input edge creates connections in both directions. `MapPanel` draws the graph and predecessor paths.

Dijkstra sets the source distance to zero and other distances to infinity. It repeatedly takes the nearest vertex, relaxes its outgoing edges and records a predecessor when it finds a shorter distance. Route reconstruction follows predecessors back from the destination. Edge weights are distances in metres and must be nonnegative. `Graph` uses Java's `PriorityQueue`; it removes and reinserts a vertex when its distance decreases. This makes removal linear in the queue size. The custom `PriorityQ` and `MinHeap` (via `Heapish`) are independent educational implementations, covered by their own tests; `Graph` does not use them.

## Project structure

```text
src/main/java/          Application, graph, data structures and Swing panel (default package)
src/test/java/          Graph, heap, queue and CSV tests
760_tatorter.csv       Town data
edges_760_tatorter.csv Connections
Dockerfile             Headless build/test image
pom.xml                Maven build and executable JAR manifest
docs/                  Historical technical notes and validation logs
```

## Prerequisites and setup

Install JDK 11 and Maven 3.9.9 or compatible versions. Use a graphical desktop session for Swing. Clone this repository, then run all commands below from its root. Maven downloads its pinned build plugins and JUnit dependency on first use.

## Build and test

```sh
mvn -B clean test
mvn -B package
```

The first command runs 14 headless tests; the second runs them again and creates `target/gps-dijkstra.jar`. Tests cover routing and predecessor behavior, the custom heap/queue, CSV parsing and bundled data. Both commands passed after this repository layout update.

## Run

```sh
java -jar target/gps-dijkstra.jar
```

The application reads both CSVs from the current working directory. To use another directory containing files with the same names:

```sh
java -Dgps.data.dir=/path/to/data -jar target/gps-dijkstra.jar
```

A native startup check confirmed the window opens and loads the bundled data. GUI interactions are not exhaustively automated.

## Data handling

`760_tatorter.csv` has 789 town rows with name, population, longitude and latitude. `edges_760_tatorter.csv` has 2,233 rows with endpoint names and distance in metres. Both are UTF-8, semicolon-separated, have a header, and use comma decimal separators. The application reads them at startup; it does not modify them or use a database. The default example route is Gävle to Valbo.

## Docker

```sh
docker build -t gps-dijkstra .
docker run --rm --network none gps-dijkstra
```

The image runs Maven verification, including tests and packaging; its default command reruns tests offline. It has no display server, so run the Swing GUI natively. Docker build and offline test execution were verified after the layout update.

## Limitations

Unreachable destinations currently yield a destination-only path with infinite distance. Missing or malformed data may be reported without stopping the application; duplicate town IDs and negative weights are not validated. Some original map selection and rendering behavior is limited. The GUI is a desktop visualization, not a navigation service.
