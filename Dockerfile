# Stage 1: Build Stage
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /build

# Copy Maven wrapper and configuration
COPY mvn* ./
COPY .mvn .mvn
COPY pom.xml .

# Copy source code
COPY src ./src

# Build the application
RUN mvn clean package -DskipTests -q

# Stage 2: Runtime Stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copy the built JAR from builder stage
COPY --from=builder /build/target/simple-java-console-app-jar-with-dependencies.jar app.jar

# Expose ports for server and client communication
EXPOSE 8888 9999

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD java -cp app.jar com.console.App || exit 1

# Set the entry point
ENTRYPOINT ["java", "-jar", "app.jar"]

# Default command
CMD ["java", "-jar", "app.jar"]