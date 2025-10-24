FROM gradle:8-jdk17 AS builder
WORKDIR /app
COPY . .
RUN gradle build -x:test

FROM openjdk:17
WORKDIR /app
COPY --from=builder /app/build/libs/wallet-manager.jar app.jar
ENV JAVA_OPTIONS=""
EXPOSE 8080

CMD java $JAVA_OPTIONS -jar app.jar