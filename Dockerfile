# 1) build con sbt
FROM hseeberger/scala-sbt:11.0.14.1_1.6.2_2.13.8 AS builder

WORKDIR /app
COPY . .
RUN sbt assembly

# 2) runtime
FROM openjdk:11-jre-slim

WORKDIR /app
COPY --from=builder /app/target/scala-2.13/app.jar .
COPY names.txt names.txt
CMD ["java", "-jar", "app.jar"]
