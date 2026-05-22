FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace

COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q clean package -DskipTests \
 && mkdir -p target/extracted \
 && java -Djarmode=tools -jar target/routing-service-*.jar \
        extract --layers --launcher --destination target/extracted

FROM eclipse-temurin:21-jre-alpine AS runtime
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
USER app

COPY --from=build --chown=app:app /workspace/target/extracted/dependencies/          ./
COPY --from=build --chown=app:app /workspace/target/extracted/spring-boot-loader/    ./
COPY --from=build --chown=app:app /workspace/target/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=app:app /workspace/target/extracted/application/           ./

EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=3s --start-period=30s --retries=3 \
    CMD wget --spider -q http://localhost:8080/routing/CZE/CZE || exit 1

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
