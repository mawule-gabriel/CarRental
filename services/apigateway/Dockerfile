FROM maven:3.9-eclipse-temurin-21 AS build

# Set working directory for build
WORKDIR /app

# Copy Maven build files and dependencies
COPY pom-docker.xml ./pom.xml
RUN mvn dependency:go-offline



# Copy source code
COPY src ./src

# Build the application, skipping tests, Checkstyle, and Git build hooks
RUN mvn clean package -DskipTests

FROM amazoncorretto:21

# Set working directory for runtime
WORKDIR /app

# Copy built jar from build stage
COPY --from=build /app/target/*.jar app.jar

# Use a non-root user for security (UID 1000 is standard non-root)
# USER 1000

# EXPOSE 8082

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]