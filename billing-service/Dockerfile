FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn install -N -DskipTests
COPY billing-service/pom.xml billing-service/
COPY billing-service/src billing-service/src/
RUN mvn -pl billing-service package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/billing-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
