# Builder
FROM eclipse-temurin:21-alpine AS builder
WORKDIR /app
COPY . /app
RUN ./gradlew clean build

# Runner
FROM eclipse-temurin:21-alpine
COPY --from=builder /app/build/libs/example-restapi-*.*.*.jar /app/example-restapi.jar
WORKDIR /app
ENTRYPOINT ["java", "-jar", "example-restapi.jar"]
EXPOSE 8080
