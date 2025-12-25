package aston.lab.orchestratorserver.controller.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static org.assertj.core.api.Assertions.assertThat;

import aston.lab.orchestratorserver.data.dto.LimitDataDto;
import aston.lab.orchestratorserver.data.dto.LoanRequestDataDto;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientEmailResponseDto;
import aston.lab.orchestratorserver.dto.ErrorDto;
import aston.lab.orchestratorserver.dto.SubRequestAutofillDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.LoanRequestInfoDto;
import aston.lab.orchestratorserver.it.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ProcessingControllerIT extends AbstractIntegrationTest {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        resetWireMocks();
    }

    @Nested
    @DisplayName("Тесты для /subrequest/autofill/{requestId}")
    class GetSubrequestAutofillData {

        private static final String VALID_REQUEST_ID = "84f3ee04-96f1-4c9c-993c-3ca3bf0907d1";
        private static final String NOT_FOUND_REQUEST_ID = "00000000-0000-0000-0000-000000000000";
        private static final String BASE_URL = "/api/v1.0/orchestrator/subrequest/autofill/";

        @Test
        @DisplayName("Успешное получение данных для автозаполнения")
        void getSubrequestAutofillData_Success() throws Exception {
            LoanRequestDataDto loanRequestData = LoanRequestDataDto.builder()
                    .nameClient("ООО Ромашка")
                    .innClient("7701234567")
                    .ogrnClient("1234567890123")
                    .formOwnership("Общество с ограниченной ответственностью")
                    .okvedClient("62.01")
                    .build();

            loanRequestServer.stubFor(
                    get(urlEqualTo("/api/v1.0/loanrequest-service/search/" + VALID_REQUEST_ID))
                            .willReturn(aResponse()
                                    .withStatus(HttpStatus.OK.value())
                                    .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                                    .withBody(objectMapper.writeValueAsString(loanRequestData))));

            LimitDataDto limitData = LimitDataDto.builder()
                    .approvedAmount(new BigDecimal("10000000.00"))
                    .remainingAmount(new BigDecimal("5000000.00"))
                    .approvedRate(new BigDecimal("13.00"))
                    .build();

            limitServer.stubFor(post(urlEqualTo("/api/v1.0/limit-service/limit"))
                    .willReturn(aResponse()
                            .withStatus(HttpStatus.OK.value())
                            .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                            .withBody(objectMapper.writeValueAsString(
                                    Collections.singletonList(limitData)))));

            ResponseEntity<SubRequestAutofillDto> response = testRestTemplate.getForEntity(
                    BASE_URL + VALID_REQUEST_ID, SubRequestAutofillDto.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            SubRequestAutofillDto responseBody = response.getBody();
            assertThat(responseBody).isNotNull();
            assertThat(responseBody.getNameClient()).isEqualTo("ООО Ромашка");
            assertThat(responseBody.getInnClient()).isEqualTo("7701234567");
            assertThat(responseBody.getApprovedAmount()).isEqualTo(new BigDecimal("10000000.00"));
            assertThat(responseBody.getRemainingAmount()).isEqualTo(new BigDecimal("5000000.00"));

            loanRequestServer.verify(
                    1,
                    getRequestedFor(urlEqualTo(
                            "/api/v1.0/loanrequest-service/search/" + VALID_REQUEST_ID)));
            limitServer.verify(1, postRequestedFor(urlEqualTo("/api/v1.0/limit-service/limit")));
        }

        @Test
        @DisplayName("Ошибка, когда данные заявки не найдены (404 Not Found)")
        void getSubrequestAutofillData_LoanRequestNotFound() {
            loanRequestServer.stubFor(
                    get(urlEqualTo("/api/v1.0/loanrequest-service/search/" + NOT_FOUND_REQUEST_ID))
                            .willReturn(aResponse().withStatus(HttpStatus.NOT_FOUND.value())));

            ResponseEntity<ErrorDto> response =
                    testRestTemplate.getForEntity(BASE_URL + NOT_FOUND_REQUEST_ID, ErrorDto.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getMessage())
                    .isEqualTo("Сервер не может найти данные согласно запросу.");

            limitServer.verify(0, postRequestedFor(urlMatching(".*/limit-service/limit.*")));
        }

        @Test
        @DisplayName("Ошибка, когда данные по лимиту не найдены")
        void getSubrequestAutofillData_LimitDataNotFound() throws Exception {
            LoanRequestDataDto loanRequestData =
                    LoanRequestDataDto.builder().nameClient("ООО Ромашка").build();
            loanRequestServer.stubFor(
                    get(urlEqualTo("/api/v1.0/loanrequest-service/search/" + VALID_REQUEST_ID))
                            .willReturn(aResponse()
                                    .withStatus(HttpStatus.OK.value())
                                    .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                                    .withBody(objectMapper.writeValueAsString(loanRequestData))));

            limitServer.stubFor(post(urlEqualTo("/api/v1.0/limit-service/limit"))
                    .willReturn(aResponse()
                            .withStatus(HttpStatus.OK.value())
                            .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                            .withBody(objectMapper.writeValueAsString(Collections.emptyList()))));

            ResponseEntity<ErrorDto> response =
                    testRestTemplate.getForEntity(BASE_URL + VALID_REQUEST_ID, ErrorDto.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getMessage())
                    .isEqualTo("Сервер не может найти данные согласно запросу.");

            loanRequestServer.verify(
                    1,
                    getRequestedFor(urlEqualTo(
                            "/api/v1.0/loanrequest-service/search/" + VALID_REQUEST_ID)));
            limitServer.verify(1, postRequestedFor(urlEqualTo("/api/v1.0/limit-service/limit")));
        }

        @Test
        @DisplayName("Ошибка, когда requestId имеет неверный формат")
        void getSubrequestAutofillData_InvalidRequestId() {
            String invalidRequestId = "invalid-uuid-format";
            ResponseEntity<ErrorDto> response =
                    testRestTemplate.getForEntity(BASE_URL + invalidRequestId, ErrorDto.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().getMessage())
                    .isEqualTo("Некорректный запрос. Проверьте параметры.");
        }
    }

    @Nested
    @DisplayName("Тесты для /client-email")
    class GetClientEmailIT {

        private static final String BASE_URL = "/api/v1.0/orchestrator/client-email";

        private HttpHeaders createHeadersWithXRequestId(UUID xRequestId) {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Request-ID", xRequestId.toString());
            return headers;
        }

        @Test
        @DisplayName("Успешное получение данных заявки")
        void getClientEmail_Success() throws Exception {
            UUID xRequestId = UUID.randomUUID();
            List<UUID> loanRequestIds = List.of(UUID.randomUUID(), UUID.randomUUID());
            UUID clientId1 = UUID.randomUUID();
            UUID clientId2 = UUID.randomUUID();

            List<LoanRequestInfoDto> loanRequests = List.of(
                    LoanRequestInfoDto.builder()
                            .requestId(loanRequestIds.get(0))
                            .clientId(clientId1)
                            .nameClient("ООО Ромашка")
                            .mainRequestId(11L)
                            .status("APPROVED")
                            .build(),
                    LoanRequestInfoDto.builder()
                            .requestId(loanRequestIds.get(1))
                            .clientId(clientId2)
                            .nameClient("ИП Иванов")
                            .mainRequestId(11L)
                            .status("PENDING")
                            .build());

            loanRequestServer.stubFor(post(urlEqualTo(
                            "/api/v1.0/loanrequest-service/request_data_message"))
                    .withHeader("Content-Type", equalTo("application/json"))
                    .withRequestBody(equalToJson(objectMapper.writeValueAsString(loanRequestIds)))
                    .willReturn(aResponse()
                            .withStatus(HttpStatus.OK.value())
                            .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                            .withBody(objectMapper.writeValueAsString(loanRequests))));

            List<ChannelNotificationDto> notifications = List.of(
                    ChannelNotificationDto.builder()
                            .clientId(clientId1)
                            .recipient("romashka@example.com")
                            .build(),
                    ChannelNotificationDto.builder()
                            .clientId(clientId2)
                            .recipient("ivanov@example.com")
                            .build());

            clientService.stubFor(post(urlEqualTo("/api/v1.0/client-service/channel_notification"))
                    .withHeader("Content-Type", equalTo("application/json"))
                    .withHeader("X-Request-ID", equalTo(xRequestId.toString()))
                    .withRequestBody(equalToJson(
                            objectMapper.writeValueAsString(List.of(clientId1, clientId2))))
                    .willReturn(aResponse()
                            .withStatus(HttpStatus.OK.value())
                            .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                            .withHeader("X-Request-ID", xRequestId.toString())
                            .withBody(objectMapper.writeValueAsString(notifications))));

            ResponseEntity<String> response = testRestTemplate.exchange(
                    BASE_URL,
                    HttpMethod.POST,
                    new HttpEntity<>(loanRequestIds, createHeadersWithXRequestId(xRequestId)),
                    String.class);

            assertThat(response)
                    .extracting(ResponseEntity::getStatusCode, resp -> resp.getHeaders()
                            .getFirst("X-Request-ID"))
                    .containsExactly(HttpStatus.OK, xRequestId.toString());

            assertThat(response.getBody()).isNotNull();

            List<ClientEmailResponseDto> result = objectMapper.readValue(
                    response.getBody(),
                    objectMapper
                            .getTypeFactory()
                            .constructCollectionType(List.class, ClientEmailResponseDto.class));

            assertThat(result)
                    .hasSize(2)
                    .satisfiesExactly(
                            first -> assertThat(first)
                                    .extracting(
                                            ClientEmailResponseDto::getRequestId,
                                            ClientEmailResponseDto::getNameClient,
                                            ClientEmailResponseDto::getClientId,
                                            ClientEmailResponseDto::getRecipient)
                                    .containsExactly(
                                            loanRequestIds.get(0),
                                            "ООО Ромашка",
                                            clientId1,
                                            "romashka@example.com"),
                            second -> assertThat(second)
                                    .extracting(
                                            ClientEmailResponseDto::getRequestId,
                                            ClientEmailResponseDto::getNameClient,
                                            ClientEmailResponseDto::getClientId,
                                            ClientEmailResponseDto::getRecipient)
                                    .containsExactly(
                                            loanRequestIds.get(1),
                                            "ИП Иванов",
                                            clientId2,
                                            "ivanov@example.com"));

            loanRequestServer.verify(
                    1,
                    postRequestedFor(
                            urlEqualTo("/api/v1.0/loanrequest-service/request_data_message")));
            clientService.verify(
                    1,
                    postRequestedFor(urlEqualTo("/api/v1.0/client-service/channel_notification")));
        }

        @Test
        @DisplayName("Невалидный формат UUID в теле запроса")
        void getClientEmail_InvalidRequestId() {
            UUID xRequestId = UUID.randomUUID();
            String invalidJson = "[\"" + "INVALID_REQUEST_ID" + "\"]";

            ResponseEntity<ErrorDto> response = testRestTemplate.postForEntity(
                    BASE_URL,
                    new HttpEntity<>(invalidJson, createHeadersWithXRequestId(xRequestId)),
                    ErrorDto.class);

            assertThat(response).satisfies(resp -> {
                assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(resp.getBody()).isNotNull();
                assertThat(resp.getBody().getMessage()).contains("Некорректный запрос");
            });
        }
    }
}
