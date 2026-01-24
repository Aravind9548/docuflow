# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Run
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
# Note: Using wildcard to match the worker jar
COPY --from=builder /app/target/docuflow-worker-*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]