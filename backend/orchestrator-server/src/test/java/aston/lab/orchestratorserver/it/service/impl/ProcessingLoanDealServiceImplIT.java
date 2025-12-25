package aston.lab.orchestratorserver.it.service.impl;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

import aston.lab.orchestratorserver.config.constant.HeaderName;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import aston.lab.orchestratorserver.it.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProcessingLoanDealServiceImplIT extends AbstractIntegrationTest {

    @Autowired
    private ObjectMapper mapper;

    @Autowired
    private MockMvc mockMvc;

    private WireMockServer loanRequestService;

    private WireMockServer clientService;

    private static final UUID X_REQUEST_ID = UUID.randomUUID();
    private static final UUID CLIENT_ID = UUID.randomUUID();

    @BeforeAll
    void initWireMocks() {
        clientService = AbstractIntegrationTest.clientService;
        loanRequestService = AbstractIntegrationTest.loanRequestServer;
    }

    @AfterEach
    void tearDown() {
        resetWireMocks();
    }

    @Nested
    @DisplayName("Тесты метода по получению каналов уведомления по номеру дочерней заявки")
    class GetNotificationChannelBySubRequestId {

        private static final String THIS_URL = "/api/v1.0/orchestrator/client-contact-details";
        private static final String CLIENT_URL = "/api/v1.0/client-service/channel_notification";
        private static final String LOAN_REQUEST_URL =
                "/api/v1.0/loanrequest-service/request_data_client";
        private static final String SUB_REQUEST_ID = "121212-1";
        private static final ChannelNotificationDto CHANNEL_NOTIFICATION_DTO =
                ChannelNotificationDto.builder()
                        .clientId(CLIENT_ID)
                        .recipient("mail@mail.com")
                        .phoneNumber("+73536402326")
                        .build();

        @Test
        @DisplayName("Успешное получение")
        void getNotificationChannelBySubRequestId_success() throws Exception {
            clientService.stubFor(post(urlEqualTo(CLIENT_URL))
                    .withHeader(HeaderName.CONTENT_TYPE, equalTo("application/json"))
                    .withHeader(HeaderName.X_REQUEST_ID, equalTo(X_REQUEST_ID.toString()))
                    .withRequestBody(equalToJson(mapper.writeValueAsString(List.of(CLIENT_ID))))
                    .willReturn(ok().withHeader(HeaderName.CONTENT_TYPE, "application/json")
                            .withHeader(HeaderName.X_REQUEST_ID, X_REQUEST_ID.toString())
                            .withBody(
                                    mapper.writeValueAsString(List.of(CHANNEL_NOTIFICATION_DTO)))));

            loanRequestService.stubFor(post(urlEqualTo(LOAN_REQUEST_URL))
                    .withHeader(HeaderName.CONTENT_TYPE, equalTo("application/json"))
                    .withHeader(HeaderName.X_REQUEST_ID, equalTo(X_REQUEST_ID.toString()))
                    .withRequestBody(equalToJson(
                            mapper.writeValueAsString(new SubRequestIdDto(SUB_REQUEST_ID))))
                    .willReturn(ok().withHeader(HeaderName.CONTENT_TYPE, "application/json")
                            .withHeader(HeaderName.X_REQUEST_ID, X_REQUEST_ID.toString())
                            .withBody(mapper.writeValueAsString(new ClientIdDto(CLIENT_ID)))));

            mockMvc.perform(MockMvcRequestBuilders.post(THIS_URL)
                            .header(HeaderName.X_REQUEST_ID, X_REQUEST_ID)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(
                                    mapper.writeValueAsString(new SubRequestIdDto(SUB_REQUEST_ID))))
                    .andExpect(MockMvcResultMatchers.status().isOk())
                    .andExpect(MockMvcResultMatchers.content()
                            .json(mapper.writeValueAsString(CHANNEL_NOTIFICATION_DTO)));
        }
    }
}
