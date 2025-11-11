FROM openjdk:17-jdk-slim
LABEL authors="gtpkt"

WORKDIR /app

COPY target/demo-0.0.1-SNAPSHOT.jar app.jar
COPY pom.xml .
COPY src ./src

EXPOSE 8080

RUN mvn package -DskipTests
ENTRYPOINT ["java", "-jar", "app.jar"]