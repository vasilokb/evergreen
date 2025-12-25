package aston.lab.notificationsserver.integration

import org.junit.jupiter.api.BeforeAll
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.TestConstructor
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.kafka.KafkaContainer
import org.testcontainers.utility.DockerImageName

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
abstract class AbstractIntegrationTest {


    companion object {

        @ServiceConnection
        @Container
        val postgres: PostgreSQLContainer<*> = PostgreSQLContainer("postgres:13-alpine")

        @ServiceConnection
        @Container
        val kafka =
            KafkaContainer(
                DockerImageName.parse("apache/kafka:latest")
            )
                .apply { start() }

        @BeforeAll
        @JvmStatic
        fun setup() {
            kafka.start()
            System.setProperty("KAFKA_BOOTSTRAP_SERVERS", kafka.bootstrapServers)
        }

    }
}
