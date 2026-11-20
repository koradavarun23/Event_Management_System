# ==============================================================================
# Multi-Stage Dockerfile for College Event Management System
# ==============================================================================

# ------------------------------------------------------------------------------
# Stage 1: Build & Package with Maven
# ------------------------------------------------------------------------------
FROM maven:3.9.6-eclipse-temurin-17-alpine AS builder

WORKDIR /build

# Copy Maven POM and pre-fetch dependencies for Docker caching
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

# Copy application source code
COPY src ./src

# Compile and package the standalone shaded executable JAR
RUN mvn package -DskipTests

# ------------------------------------------------------------------------------
# Stage 2: Lightweight Production JRE Runtime
# ------------------------------------------------------------------------------
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Metadata labels
LABEL maintainer="Varun Korada"
LABEL description="College Event Management System with Embedded Jetty & SQLite"
LABEL version="1.0.0"

# Copy the shaded executable JAR from the builder stage
COPY --from=builder /build/target/event-management-1.0.0-shaded.jar app.jar

# Expose HTTP port for the application (8081 avoids collision with Jenkins 8080)
EXPOSE 8081

# Environment variable for port
ENV PORT=8081

# Run the standalone executable Fat JAR
ENTRYPOINT ["java", "-jar", "app.jar"]
