FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/Auction-Service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
