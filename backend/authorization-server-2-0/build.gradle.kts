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
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

val springCloudStarterKubernetesClientVersion: String =
        project.findProperty("springCloudStarterKubernetesClientVersion") as? String ?: "3.2.0"
val springCloudKubernetesClientLoadbalancerVersion: String =
        project.findProperty("springCloudKubernetesClientLoadbalancerVersion") as? String ?: "3.2.0"
val springCloudStarterOpenfeignVersion: String =
        project.findProperty("springCloudStarterOpenfeignVersion") as? String ?: "4.2.0"
val springCloudStarterCircuitbreakerReactorResilience4jVersion: String =
        project.findProperty("springCloudStarterCircuitbreakerReactorResilience4jVersion") as? String ?: "3.2.0"
val springdocOpenapiStarterWebmvcUiVersion: String =
        project.findProperty("springdocOpenapiStarterWebmvcUiVersion") as? String ?: "2.8.5"
val mapstructVersion: String =
        project.findProperty("mapstructVersion") as? String ?: "1.6.3"
val mapstructProcessorVersion: String =
        project.findProperty("mapstructProcessorVersion") as? String ?: "1.6.3"
val javaJwtVersion: String =
        project.findProperty("javaJwtVersion") as? String ?: "4.4.0"
val swaggerAnnotationsVersion: String =
        project.findProperty("swaggerAnnotationsVersion") as? String ?: "2.2.28"
val bcprovJdk15onVersion: String =
        project.findProperty("bcprovJdk15onVersion") as? String ?: "1.70"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation("jakarta.servlet:jakarta.servlet-api")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-client:$springCloudStarterKubernetesClientVersion")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:$springCloudStarterOpenfeignVersion")
    implementation("org.springframework.cloud:spring-cloud-kubernetes-client-loadbalancer:$springCloudKubernetesClientLoadbalancerVersion")
    implementation("org.springframework.cloud:spring-cloud-starter-circuitbreaker-reactor-resilience4j:$springCloudStarterCircuitbreakerReactorResilience4jVersion")

    implementation("org.postgresql:postgresql")
    runtimeOnly("org.postgresql:postgresql")

    annotationProcessor("org.projectlombok:lombok")
    compileOnly("org.projectlombok:lombok")

    implementation("com.auth0:java-jwt:$javaJwtVersion")

    implementation("com.google.guava:guava")

    implementation("org.springframework.kafka:spring-kafka")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.mockito:mockito-junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("io.projectreactor:reactor-test")

    implementation("org.mapstruct:mapstruct:$mapstructVersion")
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructProcessorVersion")

    testImplementation("com.h2database:h2")
    testImplementation("org.springframework.security:spring-security-test")

    implementation("io.swagger.core.v3:swagger-annotations:$swaggerAnnotationsVersion")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springdocOpenapiStarterWebmvcUiVersion")

    implementation("org.liquibase:liquibase-core")
    implementation("org.bouncycastle:bcprov-jdk15on:$bcprovJdk15onVersion")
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
