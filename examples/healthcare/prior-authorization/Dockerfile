# Build:  mvn -B package && docker build -t healthcare-prior-authorization .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/healthcare-prior-authorization-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
