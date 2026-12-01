# Build:  mvn -B package && docker build -t telecom-network-provisioning .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/telecom-network-provisioning-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
