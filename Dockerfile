# Runs the JAR built by "mvn package", so the image needs neither Maven nor the source.
FROM eclipse-temurin:21-jre
COPY target/polleria.jar /app/polleria.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/polleria.jar"]
