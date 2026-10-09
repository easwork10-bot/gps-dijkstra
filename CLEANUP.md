# Conservative code cleanup — 2026-10-09

Baseline: 22830cf534af723fbe2b3cfe0d57bcfde0467cb9, codex/productionize.

## Changes

- Graph: final collection references; sourceVertex distinguishes the algorithm input from GUI selection; camelCase parameter names; redundant empty constructor removed. The edge comment now explains why adjacency has reverse edges while edgeList has one input edge.
- MinHeap: N/pos become size/position; consistent braces and indentation make sift-up/sift-down easier to follow.
- PriorityQ: final heap/node references, diamond syntax, direct insertion/extraction remove redundant local variables.
- MapPanel: descriptive coordinate and stroke names; removes an empty listener override, a color get/set no-op, a duplicate target condition, a dead null variable and commented-out experiments. Keeps an explanation of inverse mouse-coordinate rotation.
- DemoApp: final graph/panel references, clearer menu-item names, unused import and generated/narrative comments removed.
- Five modified Java files formatted consistently. No dependencies, packages, public signatures, datasets, build settings or tests changed. No new abstraction was needed.

## Intentionally preserved

Dijkstra relaxation, queue ordering, predecessor reconstruction and unreachable-path behavior; both Java PriorityQueue and the educational PriorityQ/MinHeap; heap allocation strategy and clear semantics; CSV partial-load/error handling; Graph.clear selection behavior; all coordinate formulas and rendering/selection behavior. In particular, the original background-edge use of getFromVertex and existing selection issues were not fixed during a behavior-preserving pass. Vertex, Edge, Heapish and IGraph remain unchanged.

## Validation

- Baseline mvn -B test and mvn -B package: PASS, 14 tests.
- Algorithm/heap group and map/application group: mvn -B test PASS, 14 each.
- Final mvn -B test and mvn -B package: PASS, 14 tests, none added or removed.
- docker build -t gps-dijkstra .: PASS; container build ran clean verify with 14 tests.
- Full and whitespace-insensitive diffs reviewed. Existing CRLF line endings retained; diff whitespace check treats CR at EOL appropriately.
- This phase did not repeat native GUI interaction checks; domain tests are not evidence of visual equivalence.
- Representative logs: audit-evidence/cleanup-validation.txt. Full local logs: parent .recovery-inspection.

The local cleanup commit SHA is recorded in the parent CLEANUP_REPORT.md. No push.
