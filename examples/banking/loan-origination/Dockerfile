# Build:  mvn -B package && docker build -t banking-loan-origination .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/banking-loan-origination-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
