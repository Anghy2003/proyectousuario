FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY target/mi-primer-api-rest-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8090
ENV AWS_REGION=us-east-2
ENTRYPOINT ["java","-jar","app.jar"]
