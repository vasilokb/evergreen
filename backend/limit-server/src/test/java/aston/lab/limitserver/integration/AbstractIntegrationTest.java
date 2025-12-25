package aston.lab.limitserver.integration;

import aston.lab.limitserver.integration.annotation.IT;
import java.time.Duration;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;

@IT
public abstract class AbstractIntegrationTest {

    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
                    DockerImageName.parse("postgres:13-alpine"))
            .withDatabaseName("testdb");
    private static final KafkaContainer kafkaContainer = new KafkaContainer(
                    DockerImageName.parse("apache/kafka-native:3.8.0"))
            .withExposedPorts(9092)
            .withStartupTimeout(Duration.ofMinutes(1));

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.liquibase.url", postgres::getJdbcUrl);
    }

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafkaContainer::getBootstrapServers);
    }

    @BeforeAll
    static void runPostgresContainer() {
        postgres.start();
        kafkaContainer.start();
    }
}
