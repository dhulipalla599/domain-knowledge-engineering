# Build:  mvn -B package && docker build -t telecom-service-assurance-and-outage-management .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/telecom-service-assurance-and-outage-management-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
