package aston.lab.orchestratorserver.it;

import aston.lab.orchestratorserver.it.annotation.IT;
import com.github.tomakehurst.wiremock.WireMockServer;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@IT
public abstract class AbstractIntegrationTest {

    protected static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
                    DockerImageName.parse("postgres:13-alpine"))
            .withDatabaseName("orchestrator_test")
            .withUsername("test")
            .withPassword("test");

    protected static WireMockServer loanRequestServer;
    protected static WireMockServer clientService;
    protected static WireMockServer limitServer;

    static {
        POSTGRES.start();
    }

    @PostConstruct
    private void startWireMocks() {
        startWireMocksStatic();
    }

    private static void startWireMocksStatic() {
        if (loanRequestServer == null) {
            loanRequestServer = new WireMockServer(8070);
            loanRequestServer.start();
        }
        if (clientService == null) {
            clientService = new WireMockServer(8071);
            clientService.start();
        }
        if (limitServer == null) {
            limitServer = new WireMockServer(8072);
            limitServer.start();
        }
    }

    @PreDestroy
    private void stopWireMocks() {
        stopWireMocksStatic();
    }

    private static void stopWireMocksStatic() {
        if (loanRequestServer != null) loanRequestServer.stop();
        if (clientService != null) clientService.stop();
        if (limitServer != null) limitServer.stop();
    }

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.liquibase.url", POSTGRES::getJdbcUrl);
        registry.add(
                "cloud.openfeign.client.config.loan-request.url",
                () -> "http://localhost:" + loanRequestServer.port());
        registry.add(
                "cloud.openfeign.client.config.client-serve.url",
                () -> "http://localhost:" + clientService.port());
        registry.add(
                "cloud.openfeign.client.config.limit-server.url",
                () -> "http://localhost:" + limitServer.port());
    }

    protected void resetWireMocks() {
        if (loanRequestServer != null) loanRequestServer.resetAll();
        if (clientService != null) clientService.resetAll();
        if (limitServer != null) limitServer.resetAll();
    }
}
