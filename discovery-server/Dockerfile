FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn install -N -DskipTests
COPY discovery-server/pom.xml discovery-server/
COPY discovery-server/src discovery-server/src/
RUN mvn -pl discovery-server package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/discovery-server/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
