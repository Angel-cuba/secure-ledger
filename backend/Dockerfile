# Stage 1: Build the Spring Boot application.
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Copy the Maven Wrapper and project configuration first
# to improve Docker layer caching.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Ensure the Maven Wrapper is executable inside the container.
RUN chmod +x mvnw

# Download project dependencies before copying the source code.
RUN ./mvnw -B dependency:go-offline

# Copy the application source code.
COPY src/ src/

# Package the application as an executable JAR.
# Integration tests are executed separately from the image build.
RUN ./mvnw -B clean package -DskipTests


# Stage 2: Create a lightweight runtime image.
FROM eclipse-temurin:21-jre

WORKDIR /app

# Create a dedicated non-root user for the application.
RUN groupadd --system spring \
    && useradd --system --gid spring spring

# Copy only the executable application artifact.
COPY --from=build --chown=spring:spring /app/target/*.jar app.jar

# Run the application with restricted privileges.
USER spring

# Document the application HTTP port.
EXPOSE 8080

# Start the Spring Boot application.
ENTRYPOINT ["java", "-jar", "app.jar"]