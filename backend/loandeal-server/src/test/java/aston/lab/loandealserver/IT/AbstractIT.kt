package aston.lab.loandealserver.IT

import aston.lab.loandealserver.IT.annotation.IT
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import org.junit.jupiter.api.BeforeAll
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container

@IT
abstract class AbstractIT {

    @Autowired protected lateinit var mockMvc: MockMvc

    protected val objectMapper: ObjectMapper =
        ObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

    companion object {

        @Container
        private val postgres = PostgreSQLContainer("postgres:13-alpine").withDatabaseName("testdb")

        @JvmStatic
        @DynamicPropertySource
        fun dynamicProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.liquibase.url", postgres::getJdbcUrl)
        }

        @JvmStatic
        @BeforeAll
        fun runPostgresContainer() {
            postgres.start()
        }
    }
}
