# ==============================================================================
# Multi-Stage Dockerfile for Spring Boot Backend (College Event Management)
# ==============================================================================

FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder
WORKDIR /build

# Cache Maven dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Build Spring Boot executable JAR
COPY src ./src
RUN mvn package -DskipTests

# ------------------------------------------------------------------------------
# Lightweight Production JRE Runtime
# ------------------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

LABEL maintainer="Varun Korada"
LABEL description="Spring Boot Backend for College Event Management System"
LABEL version="1.0.0"

# Create directory for persistent SQLite volume mounts
RUN mkdir -p /app/data

COPY --from=builder /build/target/event-management-backend-1.0.0.jar app.jar

ENV PORT=8081
ENV DB_PATH=/app/data/eventmanagement.db

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
