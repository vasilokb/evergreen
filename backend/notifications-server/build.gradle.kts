plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    kotlin("kapt") version "1.9.25"
    kotlin("plugin.jpa") version "1.9.25"
    id("io.freefair.lombok") version "8.13"
    id("org.springframework.boot") version "3.4.1"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.sonarqube") version "4.0.0.2929"
    id("jacoco")
}


group = "aston.lab"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.2.0")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6")

    implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-client:3.2.0")
    implementation("org.springframework.cloud:spring-cloud-kubernetes-client-loadbalancer:3.2.0")
    implementation("org.postgresql:postgresql:42.7.3")
    compileOnly("org.projectlombok:lombok:1.18.28")
    kapt("org.projectlombok:lombok:1.18.28")
    implementation("org.liquibase:liquibase-core")

    // Kotlin
    implementation(kotlin("stdlib-jdk8"))
    implementation(kotlin("reflect"))

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("com.ninja-squad:springmockk:4.0.2")

    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation("org.springframework.kafka:spring-kafka")
    testImplementation("org.springframework.kafka:spring-kafka-test")

    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")

    testImplementation ("org.springframework.boot:spring-boot-testcontainers")
    testImplementation ("org.testcontainers:testcontainers")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:kafka")
    testImplementation("com.github.tomakehurst:wiremock-jre8-standalone:2.35.0")
    testImplementation("org.assertj:assertj-core:3.24.2")



    implementation("org.mapstruct:mapstruct:1.6.3")
    kapt("org.mapstruct:mapstruct-processor:1.6.3")

}


kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}


kapt {
    keepJavacAnnotationProcessors = true
    correctErrorTypes = true
}


tasks.withType<Test>().configureEach {
    useJUnitPlatform() // Указываем использование JUnit для выполнения тестов
}

tasks.test {
    finalizedBy(tasks.jacocoTestReport) // JaCoCo запускается после тестов, но не триггерит их

//    jvmArgs(
//        "--add-opens", "java.base/java.lang.reflect=ALL-UNNAMED"
//    )

}

tasks.jacocoTestReport {
    reports {
        csv.required.set(false) // Не генерируем CSV отчёт
        xml.required.set(true)  // Генерируем XML отчёт
        html.required.set(true) // Генерируем HTML отчёт
    }
}

sonarqube {}

