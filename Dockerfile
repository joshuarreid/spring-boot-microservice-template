# === Build Stage ===
FROM maven:3.9.6-eclipse-temurin-17 AS build

WORKDIR /app

# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src

# Build the application; produces target/sprint-boot-template-0.0.1-SNAPSHOT.jar
RUN mvn clean package -DskipTests

# === Runtime Stage ===
FROM eclipse-temurin:17-jdk-jammy

WORKDIR /app

# Set default environment variables (can be overridden at runtime)
ENV DB_URL="jdbc:mysql://localhost:3306/sampledbo?sslmode=require"
ENV DB_USERNAME="sampleaccount"
ENV DB_PASSWORD="password"
ENV PORT=8081

# Copy the JAR from the build stage (match artifactId in pom.xml)
COPY --from=build /app/target/sprint-boot-template-0.0.1-SNAPSHOT.jar app.jar

# Run the app
ENTRYPOINT ["java", "-jar", "app.jar"]