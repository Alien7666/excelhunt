# Stage 1: build the jar inside the image, so `docker build` no longer needs a
# local `mvn package` first.
FROM maven:3.10.2-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q package -DskipTests

# Stage 2: runtime image with only the JRE and the jar.
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /build/target/Excelhunt.jar /app/Excelhunt.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/Excelhunt.jar"]
