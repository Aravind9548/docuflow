# Stage 1: Build the JAR file
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
# Download dependencies first
RUN mvn dependency:go-offline
COPY src ./src
# Build the JAR (using clean package to ensure only one JAR exists)
RUN mvn clean package -DskipTests

# Stage 2: Create the Final Image
FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
# COPY command fixed: explicitly finding the jar in the target folder
COPY --from=builder /app/target/docuflow-api-*.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]