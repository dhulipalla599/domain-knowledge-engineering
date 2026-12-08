# Build:  mvn -B package && docker build -t data-engineering-data-lakehouse-and-medallion-architecture .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/data-engineering-data-lakehouse-and-medallion-architecture-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
