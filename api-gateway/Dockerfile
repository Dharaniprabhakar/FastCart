FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn install -N -DskipTests
COPY api-gateway/pom.xml api-gateway/
COPY api-gateway/src api-gateway/src/
RUN mvn -pl api-gateway package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/api-gateway/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
