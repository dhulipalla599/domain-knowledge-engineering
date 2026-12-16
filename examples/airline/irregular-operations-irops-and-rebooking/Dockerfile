# Build:  mvn -B package && docker build -t airline-irregular-operations-irops-and-rebooking .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/airline-irregular-operations-irops-and-rebooking-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
