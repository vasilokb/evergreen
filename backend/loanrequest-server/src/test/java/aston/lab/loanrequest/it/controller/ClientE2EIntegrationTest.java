package aston.lab.loanrequest.it.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.configuration.constant.ExceptionMessage;
import aston.lab.loanrequest.configuration.constant.HeaderName;
import aston.lab.loanrequest.data.constant.FormOwnership;
import aston.lab.loanrequest.data.constant.Purpose;
import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.model.SubRequest;
import aston.lab.loanrequest.dto.ClientResponseDto;
import aston.lab.loanrequest.dto.SubRequestIdDto;
import aston.lab.loanrequest.it.AbstractIntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

class ClientE2EIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static final UUID CLIENT_ID = UUID.randomUUID();

    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();

    private static final Long MAIN_REQUEST_ID = 111000001000L;

    private static final String SUB_REQUEST_ID = MAIN_REQUEST_ID + "-1";

    private static final LoanRequest LOAN_REQUEST = LoanRequest.builder()
            .requestId(LOAN_REQUEST_ID)
            .mainRequestId(MAIN_REQUEST_ID)
            .createDate(OffsetDateTime.of(LocalDateTime.of(2025, 3, 13, 10, 0, 28), ZoneOffset.UTC))
            .amount(BigDecimal.valueOf(5000000))
            .termMonths((short) 24)
            .purpose(Purpose.fromValue("Пополнение оборотных средств"))
            .closeDate(OffsetDateTime.of(LocalDateTime.of(2025, 3, 13, 10, 0, 28), ZoneOffset.UTC)
                    .plusMonths(24))
            .status(Status.APPROVED)
            .pledge("поручительство учредителей с общей долей 100% УК")
            .comment("готовность предоставления залогового обеспечения")
            .clientId(CLIENT_ID)
            .nameClient("ООО 'ИТехнологии'")
            .formOwnership(FormOwnership.OOO)
            .innClient("1234567890")
            .ogrnClient("1234567890123")
            .okvedClient("62.01")
            .managerId(UUID.fromString("84f3ee04-96f1-4c9c-993c-3ca3bf0907d9"))
            .build();

    @BeforeEach
    void setUp() {
        LoanRequest loanRequest = loanRequestRepository.saveAndFlush(LOAN_REQUEST);
        subRequestRepository.saveAndFlush(SubRequest.builder()
                .subRequestId(SUB_REQUEST_ID)
                .subRequestStatus(Status.APPROVED.getValue())
                .mainRequest(loanRequest)
                .build());
    }

    @Nested
    @DisplayName("Метод getClient(UUID)")
    class GetClient {

        @Test
        @DisplayName("Успешный поиск клиента по id")
        void testGetClient() throws Exception {
            ClientResponseDto expected = ClientResponseDto.builder()
                    .okved(LOAN_REQUEST.getOkvedClient())
                    .ogrn(LOAN_REQUEST.getOgrnClient())
                    .inn(LOAN_REQUEST.getInnClient())
                    .formOwnership(LOAN_REQUEST.getFormOwnership().toString())
                    .clientName(LOAN_REQUEST.getNameClient())
                    .build();

            String responseJson = mockMvc.perform(get("/api/v1.0/loanrequest-service/autofill")
                            .param("clientId", CLIENT_ID.toString()))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ClientResponseDto real = objectMapper.readValue(responseJson, ClientResponseDto.class);
            assertEquals(expected, real);
        }

        @Test
        @DisplayName("Fail, если UUID не найден в БД")
        void getClient_Fail_UuidIsNotFound() throws Exception {
            // when
            mockMvc.perform(get("/api/v1.0/loanrequest-service/autofill")
                            .param("clientId", "00000000-0000-0000-0000-000000000777"))
                    // then
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }
    }

    @Nested
    @DisplayName("Тесты для метода getClientIdBySubRequestId")
    class GetClientIdBySubRequestId {

        private final String URL = "/api/v1.0/loanrequest-service/request_data_client";

        private final UUID HEADER_REQUEST_ID = UUID.randomUUID();

        @Test
        @DisplayName("Успешное  получение clientId")
        void testGetClientIdBySubRequestId_200ok() throws Exception {
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID)
                            .content(objectMapper.writeValueAsString(SubRequestIdDto.builder()
                                    .subRequestId(SUB_REQUEST_ID)
                                    .build())))
                    .andExpect(status().isOk())
                    .andExpect(
                            header().string(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID.toString()))
                    .andExpect(jsonPath("$.clientId").value(CLIENT_ID.toString()));
        }

        @Test
        @DisplayName("Дочерняя заявка не найдена")
        void testGetClientIdBySubRequestId_404_notFound() throws Exception {
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID)
                            .content(objectMapper.writeValueAsString(SubRequestIdDto.builder()
                                    .subRequestId("1212-1")
                                    .build())))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value(ExceptionMessage.CANT_FOUND_DATA_BY_REQUEST));
        }
    }
}
