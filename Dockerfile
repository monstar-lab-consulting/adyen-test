FROM amazoncorretto:17-alpine-jdk AS build
WORKDIR /app

# Install Gradle
RUN apk add --no-cache gradle

COPY . .
RUN gradle build -x test

FROM amazoncorretto:17-alpine-jdk
WORKDIR /app
COPY --from=build /app/build/libs/payment-integration-test-0.0.1-SNAPSHOT.jar payment-integration-test-0.0.1-SNAPSHOT.jar
ENTRYPOINT ["java","-jar","/app/payment-integration-test-0.0.1-SNAPSHOT.jar"]