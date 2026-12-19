# Stage 1: build the executable JAR with Gradle and JDK 21.
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /workspace

COPY gradlew ./
COPY gradle/ gradle/
COPY build.gradle settings.gradle ./
COPY src/ src/

RUN chmod +x gradlew && ./gradlew --no-daemon bootJar

# Stage 2: copy the JAR into an image with Java runtime only.
FROM eclipse-temurin:21-jre-jammy

LABEL org.opencontainers.image.source="https://github.com/hytorovich/Bank"
WORKDIR /app

COPY --from=build --chown=10001:10001 /workspace/build/libs/bank.jar /app/bank.jar
USER 10001:10001

ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/bank.jar"]
