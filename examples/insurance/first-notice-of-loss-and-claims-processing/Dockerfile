# Build:  mvn -B package && docker build -t insurance-first-notice-of-loss-and-claims-processing .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/insurance-first-notice-of-loss-and-claims-processing-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
