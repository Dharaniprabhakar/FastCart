FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn install -N -DskipTests
COPY inventory-service/pom.xml inventory-service/
COPY inventory-service/src inventory-service/src/
RUN mvn -pl inventory-service package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/inventory-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
