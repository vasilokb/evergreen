plugins {
    id("java")
    kotlin("plugin.spring") version "1.9.25"
    kotlin("jvm") version "1.9.25"
    id("org.springframework.boot") version "3.4.1"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "ru.astondevs.evergreen"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}


configurations {
    create("jaxb")
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-web-services")
    implementation("org.springframework.boot:spring-boot-starter-data-mongodb")

    // Spring Cloud
    implementation("org.springframework.cloud:spring-cloud-starter-kubernetes-client:3.2.0")
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.2.0")
    implementation("org.springframework.cloud:spring-cloud-kubernetes-client-loadbalancer:3.2.0")

    // MongoDB
    implementation("org.mongodb:mongodb-driver-sync:4.11.1")
    implementation("org.mongodb:mongodb-driver-core:4.11.1")

    // Kotlin поддержка
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")

    // JAXB для XML-биндинга
    implementation("jakarta.xml.bind:jakarta.xml.bind-api:4.0.2")
    implementation("org.glassfish.jaxb:jaxb-runtime:4.0.5") {
        exclude(group = "com.sun.activation", module = "jakarta.activation")
    }

    // SOAP/WSDL
    implementation("wsdl4j:wsdl4j")
    implementation("com.sun.xml.messaging.saaj:saaj-impl:3.0.2")
    implementation("com.sun.xml.ws:jaxws-rt:4.0.1")
    implementation("com.sun.xml.ws:jaxws-ri:4.0.1") {
        exclude(group = "com.sun.xml.ws", module = "policy")
        exclude(group = "com.sun.xml.bind", module = "jaxb-core")
    }

    // Тесты
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.3.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("io.projectreactor:reactor-test")

    // Инструменты для генерации
    "jaxb"("com.sun.xml.ws:jaxws-tools:4.0.1")
    "jaxb"("com.sun.xml.ws:jaxws-rt:4.0.1")
    "jaxb"("com.sun.xml.bind:jaxb-xjc:4.0.5") // Добавлено для XSD
//    testImplementation(kotlin("test"))
}

val generatedSourcesDir = file("${layout.buildDirectory.get()}/generated/sources/wsdl")

// Список WSDL для генерации
val wsdlFiles = listOf(
    "GetClientCreditHistory-12-1.wsdl" to "aston.lab.bkiserver.generated.getcredithistory",
    "GenerateClientCreditHistory-12-2.wsdl" to "aston.lab.bkiserver.generated.gencredithistory",
    "HistoryRequestsInBKI-12-5.wsdl" to "aston.lab.bkiserver.generated.historyrequestsinbki",
    "CalcCreditRating-12-1-1.wsdl" to "aston.lab.bkiserver.generated.calccreditrating"
)
// Создаем задачи для каждого WSDL
wsdlFiles.forEach { (wsdlName, packageName) ->
    val taskName = "genJaxb${wsdlName.replace(".wsdl", "").replaceFirstChar { it.uppercase() }}"

    tasks.register<JavaExec>(taskName) {
        group = "codegen"
        classpath = configurations["jaxb"]
        mainClass.set("com.sun.tools.ws.WsImport")

        val outputDir = generatedSourcesDir.absolutePath

        args = listOf(
            "-wsdllocation", "classpath:schemas/$wsdlName",
            "-s", outputDir,
            "-extension",
            "-Xnocompile",
            "-p", packageName,
            "src/main/resources/schemas/$wsdlName"
        )

        outputs.dir(generatedSourcesDir)
    }
}


// Общая задача для запуска всех генераций
val genAllWsdl by tasks.registering {
    group = "codegen"
    dependsOn(wsdlFiles.map { (wsdlName, _) ->
        "genJaxb${wsdlName.replace(".wsdl", "").replaceFirstChar { it.uppercase() }}"
    })
}

sourceSets {
    main {
        java {
            srcDirs(generatedSourcesDir)
        }
    }
}

tasks {
    compileJava {
        dependsOn(genAllWsdl)
    }

    compileKotlin {
        dependsOn(genAllWsdl)
        kotlinOptions {
            freeCompilerArgs = listOf("-Xjsr305=strict")
            jvmTarget = "17"
        }
    }

    test {
        useJUnitPlatform()
    }

    bootJar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    withType<Jar> {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }
}