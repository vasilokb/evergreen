package aston.lab.orchestratorserver.it.service.scheduler;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import aston.lab.orchestratorserver.config.constant.HeaderName;
import aston.lab.orchestratorserver.controller.SagaController;
import aston.lab.orchestratorserver.data.dto.ApprovedAmountResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedRateResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedTermMonthsResponseDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.it.AbstractIntegrationTest;
import aston.lab.orchestratorserver.service.scheduler.SchedulerService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SchedulerServiceIT extends AbstractIntegrationTest {

    @Autowired
    private SchedulerService schedulerService;

    @Autowired
    private SagaController sagaController;

    @Autowired
    private ObjectMapper objMapper;

    private WireMockServer limitServer;
    private WireMockServer loanRequestService;

    private static final UUID REQUEST_ID = UUID.randomUUID();
    private final String RATE_URL = "/api/v1.0/limit-service/rate";

    @BeforeAll
    void initWireMocks() {
        limitServer = AbstractIntegrationTest.limitServer;
        loanRequestService = AbstractIntegrationTest.loanRequestServer;
    }

    @AfterEach
    void tearDown() {
        resetWireMocks();
    }

    @Nested
    @DisplayName("Тесты для метода startLimitApprovalSagaAsync")
    class StartLimitApprovalSagaAsync {

        private final LoanRequestIdDto DTO = new LoanRequestIdDto(REQUEST_ID);

        @Test
        @DisplayName("Успешное выполнение LimitApprovalSaga")
        void shouldExecuteSaga_whenSagaStepsResponseOk() throws JsonProcessingException {
            executePostCalculateLimit(DTO);
            executePostCalculateTerm(DTO);
            executePostCalculateRate(DTO);
            executePostCalculateStatus(DTO);

            sagaController.startApproval(DTO);
            schedulerService.startLimitApprovalSagaAsync();

            Awaitility.await()
                    .atMost(5, TimeUnit.SECONDS)
                    .pollInterval(500, TimeUnit.MILLISECONDS)
                    .untilAsserted(() -> {
                        limitServer.verify(postRequestedFor(
                                        urlEqualTo("/api/v1.0/limit-service/calculate-limit"))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        limitServer.verify(postRequestedFor(
                                        urlEqualTo("/api/v1.0/limit-service/calculate-term"))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        limitServer.verify(postRequestedFor(urlEqualTo(RATE_URL))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        loanRequestService.verify(
                                postRequestedFor(urlEqualTo("/api/v1.0/loanrequest-service/status"))
                                        .withRequestBody(containing(REQUEST_ID.toString())));
                    });
        }

        @Test
        @DisplayName("Успешное выполнение компенсационных шагов для LimitApprovalSaga")
        void shouldCompensationsExecuteSaga_whenSagaStep4Failed() throws JsonProcessingException {
            executePostCalculateLimit(DTO);
            executePostCalculateTerm(DTO);
            executePostCalculateRate(DTO);
            executePostCalculateStatusException500(DTO);
            executeDeleteCalculateStatus(DTO);
            executeDeleteCalculateRate(DTO);
            executeDeleteCalculateTerm(DTO);
            executeDeleteCalculateLimit(DTO);

            sagaController.startApproval(DTO);
            schedulerService.startLimitApprovalSagaAsync();

            Awaitility.await()
                    .atMost(5, TimeUnit.SECONDS)
                    .pollInterval(500, TimeUnit.MILLISECONDS)
                    .untilAsserted(() -> {
                        limitServer.verify(postRequestedFor(
                                        urlEqualTo("/api/v1.0/limit-service/calculate-limit"))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        limitServer.verify(postRequestedFor(
                                        urlEqualTo("/api/v1.0/limit-service/calculate-term"))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        limitServer.verify(postRequestedFor(urlEqualTo(RATE_URL))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        loanRequestService.verify(
                                postRequestedFor(urlEqualTo("/api/v1.0/loanrequest-service/status"))
                                        .withRequestBody(containing(REQUEST_ID.toString())));

                        loanRequestService.verify(deleteRequestedFor(
                                        urlPathEqualTo("/api/v1.0/loanrequest-service" + "/status"))
                                .withQueryParam(
                                        "loanRequestId",
                                        equalTo(DTO.getLoanRequestId().toString())));

                        limitServer.verify(deleteRequestedFor(urlPathEqualTo(RATE_URL))
                                .withQueryParam(
                                        "loanRequestId",
                                        equalTo(DTO.getLoanRequestId().toString())));

                        limitServer.verify(deleteRequestedFor(
                                        urlPathEqualTo("/api/v1.0/limit-service/calculate-term"))
                                .withQueryParam(
                                        "loanRequestId",
                                        equalTo(DTO.getLoanRequestId().toString())));

                        limitServer.verify(
                                deleteRequestedFor(urlPathEqualTo("/api/v1.0/limit-service/limit"))
                                        .withQueryParam(
                                                "loanRequestId",
                                                equalTo(DTO.getLoanRequestId().toString())));
                    });
        }

        @Test
        @DisplayName("Успешное выполнение компенсационных шагов для LimitApprovalSaga")
        void shouldCompensationsExecuteSaga_whenSagaStep2Failed() throws JsonProcessingException {
            executePostCalculateLimit(DTO);
            executePostCalculateTermException500(DTO);
            executeDeleteCalculateTerm(DTO);
            executeDeleteCalculateLimit(DTO);

            sagaController.startApproval(DTO);
            schedulerService.startLimitApprovalSagaAsync();

            Awaitility.await()
                    .atMost(5, TimeUnit.SECONDS)
                    .pollInterval(500, TimeUnit.MILLISECONDS)
                    .untilAsserted(() -> {
                        limitServer.verify(postRequestedFor(
                                        urlEqualTo("/api/v1.0/limit-service/calculate-limit"))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        limitServer.verify(postRequestedFor(
                                        urlEqualTo("/api/v1.0/limit-service/calculate-term"))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        limitServer.verify(deleteRequestedFor(
                                        urlPathEqualTo("/api/v1.0/limit-service/calculate-term"))
                                .withQueryParam(
                                        "loanRequestId",
                                        equalTo(DTO.getLoanRequestId().toString())));

                        limitServer.verify(
                                deleteRequestedFor(urlPathEqualTo("/api/v1.0/limit-service/limit"))
                                        .withQueryParam(
                                                "loanRequestId",
                                                equalTo(DTO.getLoanRequestId().toString())));
                    });
        }

        @Test
        @DisplayName("Успешное выполнение компенсационных шагов для LimitApprovalSaga")
        void shouldCompensationsExecuteSaga_whenSagaStep1Failed() throws JsonProcessingException {
            executePostCalculateLimitException500(DTO);
            executeDeleteCalculateLimit(DTO);

            sagaController.startApproval(DTO);
            schedulerService.startLimitApprovalSagaAsync();

            Awaitility.await()
                    .atMost(5, TimeUnit.SECONDS)
                    .pollInterval(500, TimeUnit.MILLISECONDS)
                    .untilAsserted(() -> {
                        limitServer.verify(postRequestedFor(
                                        urlEqualTo("/api/v1.0/limit-service/calculate-limit"))
                                .withRequestBody(containing(REQUEST_ID.toString())));

                        limitServer.verify(
                                deleteRequestedFor(urlPathEqualTo("/api/v1.0/limit-service/limit"))
                                        .withQueryParam(
                                                "loanRequestId",
                                                equalTo(DTO.getLoanRequestId().toString())));
                    });
        }
    }

    private void executePostCalculateLimit(LoanRequestIdDto dto) throws JsonProcessingException {
        limitServer.stubFor(post(urlEqualTo("/api/v1.0/limit-service/calculate-limit"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(
                                new ApprovedAmountResponseDto(1_000_000)))));
    }

    private void executePostCalculateTerm(LoanRequestIdDto dto) throws JsonProcessingException {
        limitServer.stubFor(post(urlEqualTo("/api/v1.0/limit-service/calculate-term"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withHeader(HeaderName.X_SAGA_ID, matching(".*"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(
                                new ApprovedTermMonthsResponseDto(36)))));
    }

    private void executePostCalculateRate(LoanRequestIdDto dto) throws JsonProcessingException {
        limitServer.stubFor(post(urlEqualTo(RATE_URL))
                .withHeader("Content-Type", equalTo("application/json"))
                .withHeader(
                        "X-Saga-ID",
                        matching("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(
                                new ApprovedRateResponseDto(REQUEST_ID, 15)))));
    }

    private void executePostCalculateStatus(LoanRequestIdDto dto) throws JsonProcessingException {
        loanRequestService.stubFor(post(urlEqualTo("/api/v1.0/loanrequest-service/status"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(
                                new MessageResponseDto("Статус заявки успешно изменен")))));
    }

    private void executePostCalculateLimitException500(LoanRequestIdDto dto)
            throws JsonProcessingException {
        limitServer.stubFor(post(urlEqualTo("/api/v1.0/limit-service/calculate-limit"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Service Unavailable\"}")));
    }

    private void executePostCalculateTermException500(LoanRequestIdDto dto)
            throws JsonProcessingException {
        limitServer.stubFor(post(urlEqualTo("/api/v1.0/limit-service/calculate-term"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Service Unavailable\"}")));
    }

    private void executePostCalculateStatusException500(LoanRequestIdDto dto)
            throws JsonProcessingException {
        loanRequestService.stubFor(post(urlEqualTo("/api/v1.0/loanrequest-service/status"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Service Unavailable\"}")));
    }

    private void executeDeleteCalculateStatus(LoanRequestIdDto requestDto)
            throws JsonProcessingException {
        loanRequestService.stubFor(delete(urlPathEqualTo("/api/v1.0/loanrequest-service/status"))
                .withQueryParam(
                        "loanRequestId", equalTo(requestDto.getLoanRequestId().toString()))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(
                                new MessageResponseDto("Статус заявки успешно изменен")))));
    }

    private void executeDeleteCalculateRate(LoanRequestIdDto dto) throws JsonProcessingException {
        limitServer.stubFor(delete(urlPathEqualTo(RATE_URL))
                .withQueryParam("loanRequestId", equalTo(dto.getLoanRequestId().toString()))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(new MessageResponseDto(
                                "Срок кредита для заявки " + "успешно отменен")))));
    }

    private void executeDeleteCalculateTerm(LoanRequestIdDto dto) throws JsonProcessingException {
        limitServer.stubFor(delete(urlPathEqualTo("/api/v1.0/limit-service/calculate-term"))
                .withQueryParam("loanRequestId", equalTo(dto.getLoanRequestId().toString()))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(new MessageResponseDto(
                                "Срок кредита для заявки " + "успешно отменен")))));
    }

    private void executeDeleteCalculateLimit(LoanRequestIdDto dto) throws JsonProcessingException {
        limitServer.stubFor(delete(urlPathEqualTo("/api/v1.0/limit-service/limit"))
                .withQueryParam("loanRequestId", equalTo(dto.getLoanRequestId().toString()))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(new MessageResponseDto(
                                "Сумма рассчитанного кредитного" + " лимита успешно удалена")))));
    }
}
