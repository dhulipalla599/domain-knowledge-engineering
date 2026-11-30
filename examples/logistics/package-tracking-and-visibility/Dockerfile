# Build:  mvn -B package && docker build -t logistics-package-tracking-and-visibility .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/logistics-package-tracking-and-visibility-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
