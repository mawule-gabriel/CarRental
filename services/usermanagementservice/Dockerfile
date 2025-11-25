FROM maven:3.9-eclipse-temurin-21 AS build

# Set working directory for build
WORKDIR /app

# Copy Maven build files and dependencies
COPY pom-docker.xml ./pom.xml
RUN mvn dependency:go-offline

# Copy checkstyle config (if needed)
# COPY google_checks.xml ./google_checks.xml

# Copy source code
COPY src ./src

# Build the application, skipping tests, Checkstyle, and Git build hooks
RUN mvn clean package -Dmaven.test.skip=true

FROM amazoncorretto:21

# Set working directory for runtime
WORKDIR /app

# Copy built jar from build stage
COPY --from=build /app/target/*.jar app.jar



# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]