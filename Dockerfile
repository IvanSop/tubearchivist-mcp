# syntax=docker/dockerfile:1

ARG APP_VERSION=0.0.0-dev

FROM eclipse-temurin:25-jdk AS build
ARG APP_VERSION
WORKDIR /workspace

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew
COPY src ./src

# Build the boot jar and keep only that jar for the runtime stage.
RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew --no-daemon bootJar -Pversion="${APP_VERSION}" \
    && cp "$(find build/libs -maxdepth 1 -name '*.jar' ! -name '*-plain.jar' | head -n 1)" /workspace/app.jar

FROM eclipse-temurin:25-jre
ARG APP_VERSION

RUN useradd --uid 10001 --create-home --shell /usr/sbin/nologin appuser
WORKDIR /app
COPY --from=build /workspace/app.jar /app/app.jar
USER appuser

LABEL org.opencontainers.image.version="${APP_VERSION}"

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
