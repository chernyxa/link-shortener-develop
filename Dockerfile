FROM openjdk:21-jdk-slim

COPY build/libs/link-shortener-0.0.1-SNAPSHOT.jar ./link-shortener.jar

ENV TZ=Europe/Moscow

EXPOSE 8080

CMD ["java", "-jar", "link-shortener.jar"]
