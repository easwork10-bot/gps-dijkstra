# GPS / Dijkstra

Recovered Java desktop course project for shortest paths between Swedish locations. The original graph algorithm, custom data structures and Swing MapPanel are preserved. Recovery provenance and known limitations are in [PROJECT_AUDIT.md](PROJECT_AUDIT.md).

## Architecture

`DemoApp` loads CSV using `Graph`'s Scanner methods. `Vertex` holds coordinates, outgoing edges, current distance and predecessor; `Edge` holds endpoints and metre weights. Graph stores a name-to-vertex map and adjacency lists. Each input edge creates adjacency entries in both directions.

Dijkstra initializes the source at zero and others at infinity, extracts the nearest vertex, relaxes neighboring distances and records predecessors. Paths follow predecessor links back from the destination. Weights must be nonnegative. This implementation removes and reinserts vertices to update queue priorities; Java PriorityQueue.remove is linear, so this is not an optimized decrease-key implementation.

**Recovered implementation:** Graph already uses `java.util.PriorityQueue`. The separately implemented `PriorityQ` wraps `MinHeap` through `Heapish`; these educational classes remain intact and have their own tests. They are not currently wired into Graph. No algorithm was replaced during recovery.

`MapPanel` displays the graph and predecessor path using Swing. Original rotation, selection, and help controls are retained. This is a desktop application, not a web service.

## Prerequisites

- JDK 11 (not just a JRE), Maven 3.9.9; `JAVA_HOME` and PATH point to these tools.
- A desktop graphical session for the GUI.
- Docker with Linux containers only for the optional container build/test path.

Java 11 is the minimum LTS selected from the original use of local `var` and Scanner(File, Charset), both requiring Java 10 or later. The original nine Java files compile on JDK 11 without changes. Maven targets release 11 and UTF-8. Application has no external runtime dependencies; JUnit 5 is test-only. Plugin and test dependency versions are pinned.

## Build and tests

Run from repository root:

```sh
mvn -B test
mvn -B package
```

Both commands were executed successfully on 2026-10-08. Packaging also runs the 14 tests and creates `target/gps-dijkstra.jar`. Maven downloads dependencies on first use; reports are in `target/surefire-reports/`.

Tests cover known shortest paths with priority updates, bidirectional edges, predecessor reconstruction/reset, same-source paths, missing/unreachable endpoints, zero-weight edges, heap ordering/growth/clear/reuse, deterministic mixed heap operations, weighted custom PriorityQ ordering and ties, Swedish CSV parsing and both bundled datasets. Tests run headlessly; GUI startup was checked separately.

## Run the desktop GUI

From repository root, using Java 11:

```sh
java -jar target/gps-dijkstra.jar
```

Verified: window titled Dijkstra Visualization opens, loads both datasets, prints Gävle -> Valbo, and closes normally. This is a startup smoke check, not complete GUI interaction testing.

Data defaults to the current working directory. Set JVM property `gps.data.dir` when starting elsewhere. For example, from the parent workspace:

```sh
java -Dgps.data.dir=gps-dijkstra -jar gps-dijkstra/target/gps-dijkstra.jar
```

The alternate-directory behavior was verified by the same startup probe. Filenames remain fixed; both files must be in the chosen directory. No source editing is necessary.

On the recovery workstation, Java 8 was originally on PATH. The parent workspace includes a local `Enable-RecoveryTools.ps1`; dot-source it to select the downloaded JDK/Maven for the current shell. This helper is not a requirement for ordinary clones with the prerequisites installed.

## Data and provenance

- `760_tatorter.csv`: **789** location rows, despite the historical filename; name, population, longitude, latitude.
- `edges_760_tatorter.csv`: **2,233** edge rows; from-name, to-name, distance in metres.
- UTF-8, semicolon separators, first-row headers, comma decimals.
- Verified default route: Gävle -> Valbo, 10,286.52791 metres.
- Both datasets and `GPSProject.zip` are unchanged. Archived Java contents match `GPSprojekt/src` ignoring line endings; the tracked source directory is canonical. No need to extract the ZIP to build.
- Original package structure is retained via Maven's sourceDirectory setting; new tests live in `src/test/java`.
- Original Git history and source attribution (including MapPanel/About text) remain intact. This recovery does not grant a new license to original code/data.

## Docker build/test container

```sh
docker build -t gps-dijkstra .
docker run --rm --network none gps-dijkstra
```

Both were executed successfully. Image construction runs `mvn -B clean verify` (compile, 14 headless tests, package). Running the default image reruns tests offline using the dependencies baked into the image. The Maven 3.9.9 / Temurin 11 base is pinned by digest. Build needs network access on first use; rebuild with reviewed dependency/base updates when appropriate.

Optional artifact-only export, also verified:

```sh
docker build --target artifacts --output type=local,dest=target/docker .
```

This exports the JAR, datasets and test reports, without a Java runtime. The final default image retains Maven/JDK for verification; the scratch `artifacts` stage is an export target, not a runnable application image.

**GUI runtime:** no display server is supplied by these containers. Swing cannot run with headless=true, and no HTTP port exists. Run the GUI natively. X11 forwarding would require a host display server plus explicit display/socket/authorization configuration; it was not implemented or tested and is not the default workflow.

## Known original limitations

Unreachable destinations return a singleton destination path with infinite distance. This is captured as legacy behavior, not a valid reachable route. Missing/malformed data may be printed and swallowed; negative weights are unsupported; duplicate IDs are not checked. Graph.clear only clears GUI selection. Some selection/rendering issues remain in MapPanel. These are documented in the audit and deliberately left for a later behavior-change pass.

## Validation evidence

[audit-evidence](audit-evidence/) contains original startup failure, successful compilation summaries, native and container build/test results, and restored GUI startup evidence. Full local logs are also retained outside Git in the recovery workspace. No results here depend on the historical compiled files or IDE state.

## Conservative cleanup

See [CLEANUP.md](CLEANUP.md) for the behavior-preserving quality pass and validation.
