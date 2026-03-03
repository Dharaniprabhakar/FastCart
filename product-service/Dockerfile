FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn install -N -DskipTests
COPY product-service/pom.xml product-service/
COPY product-service/src product-service/src/
RUN mvn -pl product-service package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/product-service/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
