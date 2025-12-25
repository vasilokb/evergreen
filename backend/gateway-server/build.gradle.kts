plugins {
	id("java")
	id("org.springframework.boot") version "3.4.0"
	id("io.spring.dependency-management") version "1.1.7"
	id("org.sonarqube") version "4.0.0.2929"
	id("jacoco")
	id("io.freefair.lombok") version "8.4"
}

group = "ru.astondevs.evergreen"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter")
	implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-client:${property("springCloudStarterKubernetesClientVersion")}")
	compileOnly("org.projectlombok:lombok:${property("lombokVersion")}")
	annotationProcessor("org.projectlombok:lombok")
	implementation("org.mapstruct:mapstruct:${property("mupstructVersion")}")
	annotationProcessor("org.mapstruct:mapstruct-processor:${property("mupstructVersion")}")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework:spring-webmvc")
	implementation("org.springframework.cloud:spring-cloud-starter-openfeign:${property("springCloudStarterOpenfeignVersion")}")
	implementation("com.fasterxml.jackson.core:jackson-databind:${property("jacksonVersion")}")
	implementation("com.fasterxml.jackson.core:jackson-core:${property("jacksonCoreVersion")}")
	implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-xml:${property("jacksonXmlVersion")}")
	implementation("jakarta.xml.bind:jakarta.xml.bind-api:${property("jakartaXmlBindApiVersion")}")
	implementation("org.glassfish.jaxb:jaxb-runtime:${property("jaxbRuntimeVersion")}")
	implementation("jakarta.validation:jakarta.validation-api:${property("jakartaValidationVersion")}")
	implementation("org.hibernate.validator:hibernate-validator:${property("hibernateValidatorVersion")}")
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("io.swagger.core.v3:swagger-annotations:${property("swaggerAnnotationsVersion")}")
	implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${property("openapiStarterVersion")}")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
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
