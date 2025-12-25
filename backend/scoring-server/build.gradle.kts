plugins {
	id("java")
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



val springCloudStarterKubernetesClientVersion: String by project
val springCloudStarterOpenFeign: String by project
val springCloudKubernetesClientLoadBalancer: String by project
val mapstruct: String by project
val mapstructProcessor: String by project
val swaggerAnnotations: String by project
val springDocOpenapiStarter: String by project

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-web")
	annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	implementation("jakarta.validation:jakarta.validation-api")
	implementation ("org.hibernate.validator:hibernate-validator")
	implementation("org.springframework.boot:spring-boot-starter-validation")

	implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-client:$springCloudStarterKubernetesClientVersion")
	implementation("org.springframework.cloud:spring-cloud-starter-openfeign:$springCloudStarterOpenFeign")
	implementation("org.springframework.cloud:spring-cloud-kubernetes-client-loadbalancer:$springCloudKubernetesClientLoadBalancer")

	implementation("org.postgresql:postgresql")
	runtimeOnly("org.postgresql:postgresql")

	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")

	implementation("org.liquibase:liquibase-core")

	implementation("io.swagger.core.v3:swagger-annotations:$swaggerAnnotations")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springDocOpenapiStarter")

	implementation("org.mapstruct:mapstruct:$mapstruct")
	annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructProcessor")
}

tasks.withType<Test> {
	useJUnitPlatform()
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