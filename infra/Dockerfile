FROM eclipse-temurin:21.0.13.1_2-jre-noble@sha256:c862c5db428391582017756c09c9940070d33932830a4f6cc37ac2785077b52e AS base
WORKDIR /app
USER 10001:10001

FROM base AS worker
COPY worker/target/worker.jar /app/worker.jar
ENTRYPOINT ["java", "-XX:-UsePerfData", "-Xmx32m", "-jar", "/app/worker.jar"]

FROM base AS migration
COPY backend/migration/target/classes/ /app/classes/
COPY backend/migration/target/dependency/ /app/lib/
ENTRYPOINT ["java", "-cp", "/app/classes:/app/lib/*", "local.airedteam.migration.Migrate"]
