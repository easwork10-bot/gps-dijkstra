# Pinned build environment. Java Swing is run natively, not as a headless server.
FROM maven:3.9.9-eclipse-temurin-11@sha256:8d3b35643e52d707b16a3e9b52698be1b75c2b45beb5d0e37d35e881f0a18ced AS build
WORKDIR /workspace
COPY pom.xml ./
COPY GPSprojekt/src ./GPSprojekt/src
COPY src/test ./src/test
COPY 760_tatorter.csv edges_760_tatorter.csv ./
RUN mvn -B clean verify

# Optional export target: just the package, original datasets, and test reports.
FROM scratch AS artifacts
COPY --from=build /workspace/target/gps-dijkstra.jar /gps-dijkstra.jar
COPY --from=build /workspace/760_tatorter.csv /760_tatorter.csv
COPY --from=build /workspace/edges_760_tatorter.csv /edges_760_tatorter.csv
COPY --from=build /workspace/target/surefire-reports /test-reports

# Default image retains Maven/JDK for repeatable offline headless testing.
FROM build AS verification
CMD ["mvn", "-B", "-o", "test"]
