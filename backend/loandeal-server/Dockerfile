# Используем Gradle с JDK 17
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
COPY ./settings.gradle .


# Копируем файлы OpenAPI, которые необходимы для генерации
COPY .openapi-generator-java-sources.ignore .
COPY loandeal.yml .
COPY loandeal-errors.yml .
COPY loandeal-models.yml .


# Даем права на выполнение Gradle Wrapper
RUN chmod +x ./gradlew

# Проверяем Java-версию для отладки
RUN java -version

# Запускаем сборку проекта через Gradle Wrapper
RUN ./gradlew bootJar && \
    rm -rf /home/gradle/.gradle/caches && \
    ls -lah build/libs


# Создаём финальный образ с JDK 17
FROM openjdk:17

WORKDIR /app

# Копируем jar файл из стадии сборки
COPY --from=builder /app/build/libs/*.jar /app/loan-deal-server.jar

# Запускаем приложение
CMD ["java",  "-jar", "/app/loan-deal-server.jar"]
