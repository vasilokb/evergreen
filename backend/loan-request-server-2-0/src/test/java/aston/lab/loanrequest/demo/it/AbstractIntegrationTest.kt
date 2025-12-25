package aston.lab.loanrequest.demo.it

import aston.lab.loanrequest.demo.it.annotation.IntegrationTest
import org.junit.jupiter.api.BeforeAll
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.containers.wait.strategy.Wait
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.kafka.KafkaContainer
import org.testcontainers.utility.DockerImageName
import java.time.Duration

@IntegrationTest
abstract class AbstractIntegrationTest() {

    companion object {
        @ServiceConnection
        @Container
        val postgres: PostgreSQLContainer<*> = PostgreSQLContainer("postgres:13-alpine")

        @Container
        @ServiceConnection
        val kafka: KafkaContainer = KafkaContainer(
            DockerImageName.parse("apache/kafka:3.8.1")
        )
            .waitingFor(
                Wait.forListeningPort().withStartupTimeout(
                    Duration.ofMinutes(2)
                )
            )

        @BeforeAll
        @JvmStatic
        fun setup() {
            kafka.start()
            System.setProperty("KAFKA_BOOTSTRAP_SERVERS", kafka.bootstrapServers)
        }
    }
}