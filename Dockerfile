### Build Stage ###
FROM gradle:8.5-jdk21 AS builder
WORKDIR /home/gradle/project

COPY --chown=gradle:gradle build.gradle.kts settings.gradle.kts ./
COPY --chown=gradle:gradle gradle ./gradle
RUN gradle dependencies --no-daemon || true

COPY --chown=gradle:gradle src ./src
RUN gradle clean bootJar --no-daemon

### Run Stage ###
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

ENV TZ=Asia/Seoul

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=builder /home/gradle/project/build/libs/*.jar app.jar

RUN chown appuser:appgroup app.jar
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "/app/app.jar"]
