FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

RUN apk add --no-cache maven

COPY repo/ /app/

EXPOSE 8080

CMD ["mvn", "spring-boot:run"]
