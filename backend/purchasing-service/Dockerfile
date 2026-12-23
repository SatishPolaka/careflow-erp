# ---- Build stage ----
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY backend/purchasing-service/pom.xml .
RUN mvn dependency:go-offline -B
COPY backend/purchasing-service/src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage ----
FROM eclipse-temurin:25-jre-alpine
RUN apk add --no-cache curl && addgroup -S careflow && adduser -S careflow -G careflow
WORKDIR /app
COPY --from=build /build/target/*.jar app.jar
COPY database ./database
RUN chown -R careflow:careflow /app
USER careflow
EXPOSE 8085
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]