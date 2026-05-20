# ======= Build stage =======
FROM eclipse-temurin:18-jdk AS build
WORKDIR /app

COPY . .
RUN chmod +x gradlew && ./gradlew bootjar --no-daemon

# ======= Runtime stage =======
FROM eclipse-temurin:18-jre AS runtime
WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 9090
ENTRYPOINT ["java", "-jar", "app.jar"]
