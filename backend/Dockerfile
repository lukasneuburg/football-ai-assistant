FROM eclipse-temurin:21-jre

WORKDIR /app

COPY build/libs/*.jar app.jar

ENV F2_DATA_DIR=/data

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]