FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn install -N -DskipTests
COPY notification-service/pom.xml notification-service/
COPY notification-service/src notification-service/src/
RUN mvn -pl notification-service package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/notification-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
