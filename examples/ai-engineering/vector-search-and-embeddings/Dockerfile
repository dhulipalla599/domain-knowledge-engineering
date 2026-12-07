# Build:  mvn -B package && docker build -t ai-engineering-vector-search-and-embeddings .
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/ai-engineering-vector-search-and-embeddings-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
