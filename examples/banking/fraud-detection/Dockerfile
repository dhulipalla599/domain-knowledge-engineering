# Build:  mvn -B package && docker build -t banking-fraud-detection .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/banking-fraud-detection-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
