# Project Audit

## Original state
- Original HEAD: `2833ef22ae894da7956260a1da4ffd68cc8cfd2e`.
- Default branch: `main`; clean clone; local work branch: `codex/productionize`. No pushes or history changes.
- Latest commit: README update, 2025-02-14. Last source/archive upload: `eb3107c`, 2024-07-13.
- Inspected 2026-10-08 before implementation changes. Archive safely extracted outside the repository into `../.recovery-inspection/gps` after traversal checks.
- All nine archived Java files match tracked source after line-ending normalization (`git diff --no-index` returned no content changes). ZIP timestamps are July 2024; there is no evidence that it is newer. Tracked `GPSprojekt/src` is canonical. ZIP retained unchanged.

## Entry point
`DemoApp.main`, default package; launches a Swing JFrame on the event dispatch thread.

## Architecture
CSV Scanner -> Vertex/Edge -> Graph (map, vertex list, adjacency lists) -> handwritten Dijkstra -> predecessor chain -> console and MapPanel.
**Actual source differs from the proposed flow:** Dijkstra already uses `java.util.PriorityQueue` with remove/reinsert after distance changes. The custom `PriorityQ` -> `MinHeap` -> `Heapish` exists independently and is unused by Graph. Preserve all three and test independently; integrating them would change the algorithm and is deferred.
Edges are bidirectional in adjacency lists, while Graph.getEdges returns only the forward entries. Weights in bundled data are metres. Dijkstra requires nonnegative weights.

## Source layout
Nine Java files in `GPSprojekt/src/`, no package declarations. No loose generated binaries or IDE files. ZIP contains Eclipse `.classpath` and `.project`, but no compiler version setting. Preserve source layout using Maven sourceDirectory instead of a cosmetic move.

## Dependencies
Application: Java SE only (Swing/AWT, collections, Scanner). No external CSVReader class/library. No original dependency manifest.

## Data files
Root `760_tatorter.csv`, `edges_760_tatorter.csv`: UTF-8, semicolon delimiters, header rows, comma decimal separator. Keep original data bytes and filenames.

## Build process
No Maven/Gradle or build script originally. Original source successfully compiled using Temurin 11.0.32.1, `javac --release 11 -encoding UTF-8 -Xlint:all`; zero warnings. Build output went outside repository to `../.recovery-inspection/build/gps`.

## Tests
No original tests. Add deterministic JUnit tests for graph paths, predecessor reset, edge direction, bundled CSV loading, heap ordering/growth/clear, and weighted priority queue ordering. Record unsupported semantics rather than silently changing them.

## Runtime requirements
Java 10 language/API minimum: local `var` in MapPanel and Scanner(File, Charset). Choose Java 11, the next LTS, with no source downgrade. [Scanner API](https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/util/Scanner.html).
Desktop graphical session for JFrame; no server port. Original startup probe showed one window but failed loading the datasets and threw `NoSuchElementException: Start vertex not found`.

## Problems discovered
- DemoApp.java:73 and :74 hard-code `C:\\AlgoritmerPROJEKT/760_tatorter.csv` and `C:\\AlgoritmerPROJEKT/edges_760_tatorter.csv`.
- Missing files and number parse errors are printed and swallowed; partially loaded graphs can remain.
- Unreachable destination produces a singleton destination path with infinite distance, not an empty path or exception.
- Graph.clear only clears GUI selection; Dijkstra does not set the GUI startVertex field when invoked through findShortestPath.
- MapPanel draws adjacency lines toward getFromVertex (the current vertex), and repeats target null check. Preserve UI and document for later correction.
- Negative weights are not validated and unsupported by Dijkstra. Duplicate IDs and malformed CSV are not robustly handled.
- Initial host only had Java 8 JRE, no javac/Maven on PATH. Portable checksum-verified JDK/Maven downloaded locally. Docker engine initially stopped; started for validation.

## Cleanup opportunities
Ignore target/classes/IDE artifacts. Retain archive for provenance, exclude it from Docker context. Leave algorithms and MapPanel unchanged.

## Docker feasibility
Docker provides reproducible compile/test/package and headless domain verification. Swing requires a display server, so the build container is not a GUI runtime or web server. Native Java GUI is primary. X11 is optional and deferred; no fake headless GUI support.

## Recommended modernization
Minimal Maven build targeting release 11, UTF-8, pinned plugins and JUnit; relative/configurable dataset paths; executable JAR; Docker build/test/package stage and artifact stage. Broader error handling, custom-queue integration, and graphical correctness changes require a later scope.

## Recovery validation (2026-10-08)
- All three audits completed before source edits. Only DemoApp data path lines changed in existing GPS Java files; Graph, MapPanel, MinHeap and PriorityQ remain byte-for-byte unchanged from original tracked files.
- `mvn -B test`: 14 passed, 0 failures/errors/skips (Temurin 11.0.32.1, Maven 3.9.9, Windows).
- `mvn -B package`: passed, produced executable target/gps-dijkstra.jar; 14 tests passed.
- Packaged GUI startup: relative root datasets loaded, Gävle -> Valbo printed, Dijkstra Visualization window opened and closed normally. Alternate data directory startup also passed. No full GUI interaction coverage claimed.
- `docker build -t gps-dijkstra .`: passed; Linux container clean verify and 14 tests passed.
- `docker run --rm --network none gps-dijkstra`: passed; 14 tests rerun offline.
- `docker build --target artifacts --output type=local,dest=target/docker .`: passed; JAR, CSV files, test reports exported.
- Dataset loading counted 789 vertices and 2233 forward edges. Gävle -> Valbo: 10286.52791 metres.
- Docker base digest: sha256:8d3b35643e52d707b16a3e9b52698be1b75c2b45beb5d0e37d35e881f0a18ced.
- Build output is ignored. Native GUI remains primary; container GUI not implemented or claimed.
- No pushes, commits, history rewriting, or modifications to original ZIP/CSV files.
