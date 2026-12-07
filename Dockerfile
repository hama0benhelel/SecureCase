FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY target/securecase-0.0.1-SNAPSHOT.jar /app/securecase.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/securecase.jar"]