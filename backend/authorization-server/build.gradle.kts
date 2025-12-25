plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.4.1"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.sonarqube") version "4.0.0.2929"
    id("jacoco")
}

group = "ru.astondevs.evergreen"
version = "0.0.1-SNAPSHOT"


java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
//        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}


dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("jakarta.servlet:jakarta.servlet-api:6.0.0")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-client:3.2.0")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.2.0")
    implementation("org.springframework.cloud:spring-cloud-kubernetes-client-loadbalancer:3.2.0")
    implementation("org.springframework.cloud:spring-cloud-starter-circuitbreaker-reactor-resilience4j:3.2.0")

    implementation("org.postgresql:postgresql")
    runtimeOnly("org.postgresql:postgresql")

    annotationProcessor("org.projectlombok:lombok")
    compileOnly("org.projectlombok:lombok")

    implementation("com.auth0:java-jwt:4.4.0")

    implementation("com.google.guava:guava:31.1-jre")

    implementation("org.springframework.kafka:spring-kafka")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.mockito:mockito-junit-jupiter:5.14.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("io.projectreactor:reactor-test")

    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

    testImplementation("com.h2database:h2:2.1.214")
    testImplementation("org.springframework.security:spring-security-test")

    implementation("io.swagger.core.v3:swagger-annotations:2.2.28")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.5")

    implementation("org.liquibase:liquibase-core:4.22.0")
    implementation("org.bouncycastle:bcprov-jdk15on:1.70")
}


tasks.withType<Test>().configureEach {
    useJUnitPlatform() // Указываем использование JUnit для выполнения тестов
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport) // JaCoCo запускается после тестов, но не триггерит их
}

tasks.jacocoTestReport {
    reports {
        csv.required.set(false) // Не генерируем CSV отчёт
        xml.required.set(true)  // Генерируем XML отчёт
        html.required.set(true) // Генерируем HTML отчёт
    }
}

sonarqube {}

