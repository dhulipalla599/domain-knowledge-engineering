# Build:  mvn -B package && docker build -t airline-crew-scheduling .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/airline-crew-scheduling-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
