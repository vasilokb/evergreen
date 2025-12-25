# Stage 1: Сборка проекта
FROM gradle:8.14.3-jdk17-ubi-minimal AS builder

# Объявляем build-args для кредов
ARG Nexus_user
ARG Nexus_pass

# Прописываем их в ENV, чтобы gradle их видел как переменные окружения
ENV Nexus_user=${Nexus_user}
ENV Nexus_pass=${Nexus_pass}

#Устанавливаем рабочую директорию
WORKDIR /app

#Копируем только файлы зависимостей
COPY ./build.gradle .
COPY ./gradlew .
COPY ./gradle ./gradle
COPY ./settings.gradle .
#COPY ./settings.gradle.kts .

#Даем права на выполнение Gradle Wrapper Скачиваем зависимости (кэшируемый слой)
RUN ls -R /app
RUN chmod +x ./gradlew && \
./gradlew dependencies --no-daemon &&\
    rm -rf ~/.gradle/caches

#Копируем исходный код
COPY ./src ./src

#Запускаем сборку проекта через Gradle Wrapper без демона
RUN Nexus_user=${Nexus_user} Nexus_pass=${Nexus_pass} \
    ./gradlew bootJar --no-daemon \
    -PNexus_user=${Nexus_user} -PNexus_pass=${Nexus_pass} \
    && ls -lah build/libs

# Stage 2: Создаем финальный минимальный образ
FROM eclipse-temurin:17-jre-alpine

#Метаданные
LABEL org.opencontainers.image.title="client-server" \
      org.opencontainers.image.description="A simple Java application" \
      org.opencontainers.image.version="1.0.0" \
      org.opencontainers.image.authors="John Doe <john.doe@example.com>"

#Документируем порты
EXPOSE 8080

#Создаем non-root пользователя
RUN addgroup -S javauser && adduser -S -s /bin/false -G javauser javauser

WORKDIR /app

#Копируем jar файл из стадии сборки
COPY --from=builder --chown=javauser:javauser /app/build/libs/*.jar client-server.jar

#Явное указание пользователя
USER javauser:javauser

#Запускаем приложение
CMD ["java", "-jar", "client-server.jar"]
