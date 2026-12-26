# Step 1: build the jar
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q package -DskipTests

# Step 2: a smaller image with only Java and the jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/jobcheck-1.0.0.jar app.jar
USER nobody
EXPOSE 8080
# Render's free server has 512 MB, so keep the heap well below that
CMD ["java", "-Xmx280m", "-XX:+UseSerialGC", "-jar", "app.jar"]
