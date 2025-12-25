# Stage 1: Используем Gradle с JDK для стадии сборки
FROM gradle:8.11.1-jdk17 AS builder

# Объявляем build-args для кредов
ARG Nexus_user
ARG Nexus_pass

# Прописываем их в ENV, чтобы gradle их видел как переменные окружения
ENV Nexus_user=${Nexus_user}
ENV Nexus_pass=${Nexus_pass}

WORKDIR /app

# Копируем исходники и файлы Gradle Wrapper
COPY ./src ./src
COPY ./build.gradle .
COPY ./gradlew .
COPY ./gradle ./gradle
COPY ./openapi ./openapi
COPY ./settings.gradle .

# Даем права на выполнение Gradle Wrapper
RUN chmod +x ./gradlew

# Проверяем Java-версию для отладки
RUN java -version

# Сборка и очистка кеша, чтобы Kaniko не упал
RUN ./gradlew bootJar && \
    rm -rf /home/gradle/.gradle/caches && \
    ls -lah build/libs

# Stage 2: Финальный минимальный образ
FROM openjdk:17

WORKDIR /app

# Копируем jar файл из стадии сборки
COPY --from=builder /app/build/libs/*.jar /app/current-account-server.jar

# Создаем директорию для логов и задаем права
RUN mkdir -p /logs && \
    chown -R 1000:1000 /logs && \
    chmod -R 770 /logs

# Запускаем приложение от пользователя с UID 1000
USER 1000:1000

CMD ["java", "-jar", "/app/current-account-server.jar"]