package aston.lab.orchestratorserver.it.service.impl;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.LimitExpirationNotificationRequestDto;
import aston.lab.orchestratorserver.dto.LimitWithClientInfoResponseDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.LoanRequestInfoDto;
import aston.lab.orchestratorserver.it.AbstractIntegrationTest;
import aston.lab.orchestratorserver.service.ProcessingLimitService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import feign.FeignException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProcessingLimitServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private ProcessingLimitService processingLimitService;

    @Autowired
    private ObjectMapper objMapper;

    private WireMockServer loanRequestService;

    private WireMockServer clientService;

    static final UUID REQUEST_ID = UUID.randomUUID();

    static final UUID CLIENT_ID = UUID.randomUUID();

    static final UUID X_REQUEST_ID = UUID.randomUUID();

    private final LoanRequestInfoDto MOCK_LOAN_REQUEST_INFO = new LoanRequestInfoDto(
            REQUEST_ID, 123456789L, CLIENT_ID, "OOO Technologies", "Approved");

    private final ChannelNotificationDto MOCK_CLIENT_CONTACT_DTO =
            new ChannelNotificationDto(CLIENT_ID, "ivanov22@mail.com", "+73536402326");

    private final LimitExpirationNotificationRequestDto REQUEST_DTO =
            new LimitExpirationNotificationRequestDto(
                    REQUEST_ID, OffsetDateTime.now().plusDays(7));

    private final LimitWithClientInfoResponseDto RESPONSE_DTO = new LimitWithClientInfoResponseDto(
            "ivanov22@mail.com",
            REQUEST_DTO.getLoanRequestId(),
            123456789L,
            "OOO Technologies",
            "Approved",
            REQUEST_DTO.getDecisionValidUntil());

    @BeforeAll
    void initWireMocks() {
        clientService = AbstractIntegrationTest.clientService;
        loanRequestService = AbstractIntegrationTest.loanRequestServer;
    }

    @AfterEach
    void tearDown() {
        resetWireMocks();
    }

    @BeforeEach
    void setupStubs() throws JsonProcessingException {
        loanRequestService.stubFor(post(urlEqualTo(
                        "/api/v1.0/loanrequest-service/request_data_message"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withRequestBody(equalToJson("[\"" + REQUEST_ID + "\"]"))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withBody(objMapper.writeValueAsString(List.of(MOCK_LOAN_REQUEST_INFO)))));
    }

    @Test
    @DisplayName("Успешное выполнение метода")
    void aggregateClientData_shouldReturnAggregatedData() throws JsonProcessingException {
        clientService.stubFor(post(urlEqualTo("/api/v1.0/client-service/channel_notification"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withHeader("X-Request-ID", equalTo(X_REQUEST_ID.toString()))
                .withRequestBody(equalToJson("[\"" + CLIENT_ID + "\"]"))
                .willReturn(ok().withHeader("Content-Type", "application/json")
                        .withHeader("X-Request-ID", X_REQUEST_ID.toString())
                        .withBody(objMapper.writeValueAsString(List.of(MOCK_CLIENT_CONTACT_DTO)))));

        var result = processingLimitService.aggregateClientData(X_REQUEST_ID, List.of(REQUEST_DTO));

        loanRequestService.verify(
                postRequestedFor(urlEqualTo("/api/v1.0/loanrequest-service/request_data_message")));
        clientService.verify(
                postRequestedFor(urlEqualTo("/api/v1.0/client-service/channel_notification")));

        assertThat(result).hasSize(1).first().usingRecursiveComparison().isEqualTo(RESPONSE_DTO);
    }

    @Test
    @DisplayName("Ошибка при вызове client-service должна приводить к исключению")
    void aggregateClientData_whenClientServiceFails_shouldThrowException() {
        clientService.stubFor(post(urlEqualTo("/api/v1.0/client-service/channel_notification"))
                .withHeader("Content-Type", equalTo("application/json"))
                .withHeader("X-Request-ID", equalTo(X_REQUEST_ID.toString()))
                .withRequestBody(equalToJson("[\"" + CLIENT_ID + "\"]"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withHeader("X-Request-ID", X_REQUEST_ID.toString())
                        .withBody("{\"message\":\"Internal Server Error\"}")));

        assertThrows(
                FeignException.class,
                () -> processingLimitService.aggregateClientData(
                        X_REQUEST_ID, List.of(REQUEST_DTO)));

        loanRequestService.verify(
                postRequestedFor(urlEqualTo("/api/v1.0/loanrequest-service/request_data_message")));
        clientService.verify(
                postRequestedFor(urlEqualTo("/api/v1.0/client-service/channel_notification")));
    }
}
