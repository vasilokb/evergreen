# Stage 1: Сборка проекта
FROM gradle:8.14.3-jdk17-ubi-minimal AS builder

ARG Nexus_user
ARG Nexus_pass

ENV Nexus_user=${Nexus_user}
ENV Nexus_pass=${Nexus_pass}

WORKDIR /app

# Копируем только то, что нужно Gradle
COPY build.gradle.kts settings.gradle.kts ./
# если есть gradle.properties — тоже сюда
# COPY gradle.properties ./

RUN gradle dependencies --no-daemon || true

# Копируем исходники
COPY src ./src

RUN gradle bootJar --no-daemon -x test \
    -PNexus_user=${Nexus_user} \
    -PNexus_pass=${Nexus_pass} \
  && ls -lah build/libs

# Stage 2: минимальный образ
FROM eclipse-temurin:17-jre-alpine

LABEL org.opencontainers.image.title="authorization-server" \
      org.opencontainers.image.description="A simple Java application" \
      org.opencontainers.image.version="1.0.0" \
      org.opencontainers.image.authors="John Doe <john.doe@example.com>"

EXPOSE 8080

RUN addgroup -S javauser && adduser -S -s /bin/false -G javauser javauser

WORKDIR /app

COPY --from=builder --chown=javauser:javauser /app/build/libs/*.jar authorization-server.jar

USER javauser:javauser

CMD ["java", "-jar", "/app/authorization-server.jar"]
