# Build:  mvn -B package && docker build -t capital-markets-portfolio-accounting-and-positions .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/capital-markets-portfolio-accounting-and-positions-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
