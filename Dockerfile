# Base image that already contains Java 17
FROM eclipse-temurin:17-jre

WORKDIR /app

# Put the built jar inside the image (run: mvn clean package first)
COPY target/app.jar app.jar

EXPOSE 8080

# Start the application automatically when a container is created
ENTRYPOINT ["java", "-jar", "app.jar"]
