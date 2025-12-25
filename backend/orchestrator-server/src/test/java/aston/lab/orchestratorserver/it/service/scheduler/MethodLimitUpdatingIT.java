package aston.lab.orchestratorserver.it.service.scheduler;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.patch;
import static com.github.tomakehurst.wiremock.client.WireMock.patchRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

import aston.lab.orchestratorserver.controller.SagaController;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceRequestDto;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceResponseDto;
import aston.lab.orchestratorserver.dto.LimitUpdateRequestDto;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MethodLimitUpdatingIT extends AbstractIntegrationTest {

    @Autowired
    private SchedulerService schedulerService;

    @Autowired
    private SagaController sagaController;

    @Autowired
    private ObjectMapper objMapper;

    private WireMockServer limitServer;
    private WireMockServer loanRequestService;
    private final UUID requestId = UUID.randomUUID();
    private final String mainRequestId = UUID.randomUUID().toString();
    private final LimitUpdateRequestDto limitUpdateRequestDto =
            new LimitUpdateRequestDto(requestId, mainRequestId, 100000);

    private final CalculateBalanceResponseDto calculateBalanceResponseDto =
            new CalculateBalanceResponseDto(requestId, 50000);

    private final CalculateBalanceRequestDto calculateBalanceRequestDto =
            new CalculateBalanceRequestDto(requestId, 100000);

    @BeforeAll
    void initWireMocks() {
        limitServer = AbstractIntegrationTest.limitServer;
        loanRequestService = AbstractIntegrationTest.loanRequestServer;
    }

    @AfterEach
    void tearDown() {
        resetWireMocks();
    }

    @Test
    @DisplayName("Успешное выполнение LimitUpdating")
    void shouldExecuteSaga_whenSagaStepsResponseOk() throws JsonProcessingException {
        executePostSubrequest(limitUpdateRequestDto);
        executePatchCalcBalance(calculateBalanceRequestDto);

        sagaController.startUpdating(limitUpdateRequestDto);
        schedulerService.startLimitUpdatingSagaAsync();

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    loanRequestService.verify(
                            postRequestedFor(urlEqualTo("/api/v1.0/loanrequest-service/subrequest"))
                                    .withRequestBody(equalToJson(
                                            objMapper.writeValueAsString(limitUpdateRequestDto))));

                    limitServer.verify(
                            patchRequestedFor(urlEqualTo("/api/v1.0/limit-service/calc-balance"))
                                    .withRequestBody(equalToJson(objMapper.writeValueAsString(
                                            calculateBalanceRequestDto))));
                });
    }

    @Test
    @DisplayName("Успешное выполнение компенсационного шага")
    void shouldCompensationExecuteSaga_whenSaga1Failed() throws JsonProcessingException {
        executePostSubrequestException(limitUpdateRequestDto);
        executeDeleteSubrequest();

        sagaController.startUpdating(limitUpdateRequestDto);
        schedulerService.startLimitUpdatingSagaAsync();

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    loanRequestService.verify(
                            postRequestedFor(urlEqualTo("/api/v1.0/loanrequest-service/subrequest"))
                                    .withRequestBody(equalToJson(
                                            objMapper.writeValueAsString(limitUpdateRequestDto))));

                    loanRequestService.verify(deleteRequestedFor(
                                    urlPathEqualTo("/api/v1.0/loanrequest-service" + "/subrequest"))
                            .withQueryParam("subRequestId", equalTo(requestId.toString())));
                });
    }

    @Test
    @DisplayName("Успешное выполнение компенсационного шага")
    void shouldCompensationExecuteSaga_whenSaga2Failed() throws JsonProcessingException {
        executePostSubrequest(limitUpdateRequestDto);
        executePatchCalcBalanceException(calculateBalanceRequestDto);

        sagaController.startUpdating(limitUpdateRequestDto);
        schedulerService.startLimitUpdatingSagaAsync();

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    loanRequestService.verify(
                            postRequestedFor(urlEqualTo("/api/v1.0/loanrequest-service/subrequest"))
                                    .withRequestBody(equalToJson(
                                            objMapper.writeValueAsString(limitUpdateRequestDto))));

                    limitServer.verify(
                            patchRequestedFor(urlEqualTo("/api/v1.0/limit-service/calc-balance"))
                                    .withRequestBody(equalToJson(objMapper.writeValueAsString(
                                            calculateBalanceRequestDto))));
                });
    }

    private void executePostSubrequest(LimitUpdateRequestDto dto) throws JsonProcessingException {
        loanRequestService.stubFor(post(urlEqualTo("/api/v1.0/loanrequest-service/subrequest"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(
                                new MessageResponseDto("Ваша заявка успешно создана")))));
    }

    private void executePostSubrequestException(LimitUpdateRequestDto dto)
            throws JsonProcessingException {
        loanRequestService.stubFor(post(urlEqualTo("/api/v1.0/loanrequest-service/subrequest"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Service Unavailable\"}")));
    }

    private void executePatchCalcBalance(CalculateBalanceRequestDto dto)
            throws JsonProcessingException {
        limitServer.stubFor(patch(urlEqualTo("/api/v1.0/limit-service/calc-balance"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(calculateBalanceResponseDto))));
    }

    private void executePatchCalcBalanceException(CalculateBalanceRequestDto dto)
            throws JsonProcessingException {
        limitServer.stubFor(patch(urlEqualTo("/api/v1.0/limit-service/calc-balance"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson(objMapper.writeValueAsString(dto)))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Service Unavailable\"}")));
    }

    private void executeDeleteSubrequest() throws JsonProcessingException {
        loanRequestService.stubFor(
                delete(urlPathEqualTo("/api/v1.0/loanrequest-service/subrequest"))
                        .withQueryParam("subRequestId", equalTo(requestId.toString()))
                        .willReturn(ok().withHeader("Content-Type", "application/json")
                                .withBody(objMapper.writeValueAsString(new MessageResponseDto(
                                        "Дочерняя заявка успешно " + "отменена")))));
    }
}
