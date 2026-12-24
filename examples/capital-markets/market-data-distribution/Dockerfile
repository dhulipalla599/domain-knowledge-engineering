# Build:  mvn -B package && docker build -t capital-markets-market-data-distribution .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/capital-markets-market-data-distribution-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
