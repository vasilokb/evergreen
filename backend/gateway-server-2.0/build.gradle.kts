plugins {
	id("java")
	kotlin("plugin.spring") version "1.9.25"
	kotlin("jvm") version "1.9.25"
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

repositories {
	mavenCentral()
}

dependencyManagement {
	imports {
		mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
	}
}

dependencies {
	// Spring Boot core
	implementation("org.springframework.boot:spring-boot-starter")
	implementation("org.springframework.boot:spring-boot-starter-webflux")
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-validation")

	// Spring Cloud Gateway
	implementation("org.springframework.cloud:spring-cloud-starter-gateway")

	// JWT
	implementation("com.auth0:java-jwt:${property("javaJwtVersion")}")

	// PostgreSQL + R2DBC
	implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")
	runtimeOnly("org.postgresql:r2dbc-postgresql")

	//(опционально, если будем использовать сервис-реестр)
	//implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")

	// Kubernetes / LoadBalancer / Circuit Breaker
	implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-client:${property("springCloudStarterKubernetesClientVersion")}")
	implementation("org.springframework.cloud:spring-cloud-kubernetes-client-loadbalancer:${property("springCloudStarterKubernetesClientVersion")}")
	implementation("org.springframework.cloud:spring-cloud-starter-circuitbreaker-reactor-resilience4j:${property("springCloudStarterKubernetesClientVersion")}")

	// Lombok
	compileOnly("org.projectlombok:lombok:${property("lombokVersion")}")
	annotationProcessor("org.projectlombok:lombok")

	// MapStruct
	implementation("org.mapstruct:mapstruct:${property("mapstructVersion")}")
	annotationProcessor("org.mapstruct:mapstruct-processor:${property("mapstructVersion")}")

	// Kotlin + Reactor
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")

	// Jackson / Validation / JAXB
	implementation("com.fasterxml.jackson.module:jackson-module-kotlin:${property("jacksonKotlinVersion")}")
	implementation("com.fasterxml.jackson.core:jackson-databind:${property("jacksonVersion")}")
	implementation("com.fasterxml.jackson.core:jackson-core:${property("jacksonCoreVersion")}")
	implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-xml:${property("jacksonXmlVersion")}")
	implementation("jakarta.xml.bind:jakarta.xml.bind-api:${property("jakartaXmlBindApiVersion")}")
	implementation("org.glassfish.jaxb:jaxb-runtime:${property("jaxbRuntimeVersion")}")
	implementation("jakarta.validation:jakarta.validation-api:${property("jakartaValidationVersion")}")
	implementation("org.hibernate.validator:hibernate-validator:${property("hibernateValidatorVersion")}")

	// Tests
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")

	implementation(kotlin("stdlib-jdk8"))
}

tasks.withType<Test>().configureEach {
	useJUnitPlatform()
}

tasks.test {
	finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
	reports {
		csv.required.set(false)
		xml.required.set(true)
		html.required.set(true)
	}
}

sonar {}
