
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY backend/resolve-aqui-api/resolve-aqui-api/pom.xml .

COPY backend/resolve-aqui-api/resolve-aqui-api/.mvn .mvn
COPY backend/resolve-aqui-api/resolve-aqui-api/mvnw .

COPY backend/resolve-aqui-api/resolve-aqui-api/src src

RUN chmod +x mvnw
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
