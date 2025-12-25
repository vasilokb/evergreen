package aston.lab.loanrequest.it;

import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import aston.lab.loanrequest.it.annotation.IT;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@IT
public abstract class AbstractIntegrationTest {

    @Autowired
    protected LoanRequestRepository loanRequestRepository;

    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
                    DockerImageName.parse("postgres:13-alpine"))
            .withDatabaseName("loan_request_test");

    @Autowired
    protected SubRequestRepository subRequestRepository;

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.liquibase.url", postgres::getJdbcUrl);
    }

    @BeforeAll
    static void runPostgresContainer() {
        postgres.start();
    }

    @AfterEach
    void afterEach() {
        subRequestRepository.deleteAll();
        loanRequestRepository.deleteAll();
    }
}
