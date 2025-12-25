# Стадия сборки
FROM gradle:8.11.1-jdk17 AS builder

WORKDIR /app

# Копируем build-скрипт и всё, что нужно для сборки
COPY build.gradle .

COPY openapi ./openapi

# Копируем исходники
COPY src ./src

# Просто для проверки, что JDK норм
RUN java -version
RUN gradle -v

# Сборка jar-а. ИСПОЛЬЗУЕМ gradle, НЕ gradlew
RUN gradle bootJar --no-daemon -x test -Pkotlin.compiler.execution.strategy=in-process && ls -lah build/libs

# Стадия рантайма
FROM openjdk:17

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar loanrequest-server.jar

CMD ["java", "-jar", "loanrequest-server.jar"]
