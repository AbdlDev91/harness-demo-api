FROM eclipse-temurin:21-jre
ENV TZ=Europe/Paris
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
