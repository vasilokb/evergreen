# Employee  service

[![Java 17](https://img.shields.io/badge/Java-17+-orange?logo=openjdk)]()
[![Gradle](https://img.shields.io/badge/Gradle-8.x-brightgreen?logo=gradle)]()
[![Spring boot](https://img.shields.io/badge/Spring%20boot-3.4.1-green?logo=spring)]()
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-*-blue?logo=postgresql)]()

#Описание

Микросервис предназначен для регистрирования новых сотрудников, изменения данных профиля

# Технологии

- **Язык программирования**: [Java 17](https://openjdk.org/projects/jdk/17/)
- **Сборка и зависимости**: [Gradle 8.x](https://gradle.org/)
- **Фреймворк**: [Spring boot](https://spring.io/projects/spring-boot)
- **База данных**: [PostgreqSQL](https://www.postgresql.org/docs/)
- **Дополнительно**:
    - **Lombok**
    - **SLF4J**
    - **Mockito**

# Настройка проекта
Проект настраивается согласно документации:
[Онбординг в Java - Настройка проекта](https://wiki.astondevs.ru/display/EVERGREEN/Java)

# Структура проекта
```
src/
├── main/
│   └── java/
│       └── aston/lab/
│           └── employeeserver/
│               ├── annotation      # Пакет для кастомных аннотаций
│               ├── config          # Конфигурация сервиса
│               ├── constant        # Пакет для хранения констант (Enum)
│               ├── controller      # Пакет для контроллеров
│               ├── data            # Пакет для сущностей и их представления в БД
│               ├── dto             # Пакет для DTO
│               ├── exception       # Пакет для исключений и ExceptionHandler
│               ├── factory         # Пакет для формирования уведомлений для kafka
│               ├── mapper          # Пакет для классов преобразования объектов
│               ├── notification    # Пакет отправки уведомлений
│               ├── service         # Пакет с основной логикой сервиса
│               └── validator       # Пакет кастомных валидаторов
├── test/                           
│   └── java/                       # Тесты (сгруппированы по пакетам)
DockerFile
```