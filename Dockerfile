# ---- Build stage ----
FROM gradle:8.14-jdk21 AS build
WORKDIR /app

# Cache dependencies
COPY build.gradle.kts settings.gradle.kts ./
COPY gradle gradle
COPY gradlew gradlew
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon || true

# Build application
COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# ---- Run stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Non-root user
RUN useradd -r -s /bin/false appuser

COPY --from=build /app/build/libs/*.jar app.jar

ENV JAVA_OPTS=""
# Railway provides PORT; app also supports SERVER_PORT.
EXPOSE 8080

USER appuser
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=${PORT:-${SERVER_PORT:-8080}} -jar app.jar"]
