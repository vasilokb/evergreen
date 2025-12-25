package aston.lab.orchestratorserver.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.orchestratorserver.dto.ClientEmailResponseDto;
import aston.lab.orchestratorserver.dto.LimitExpirationNotificationRequestDto;
import aston.lab.orchestratorserver.dto.LimitWithClientInfoResponseDto;
import aston.lab.orchestratorserver.it.AbstractIntegrationTest;
import aston.lab.orchestratorserver.service.ProcessingLimitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

class ProcessingLimitControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProcessingLimitService limitService;

    private static final String URL = "/api/v1.0/orchestrator/client-info";

    private static final UUID X_REQUEST_ID = UUID.randomUUID();

    private final LimitExpirationNotificationRequestDto REQUEST_DTO =
            new LimitExpirationNotificationRequestDto(UUID.randomUUID(), OffsetDateTime.now());

    private final LimitWithClientInfoResponseDto RESPONSE_DTO = new LimitWithClientInfoResponseDto(
            "ivanov22@mail.com",
            REQUEST_DTO.getLoanRequestId(),
            123456789L,
            "OOO Technologies",
            "Approved",
            REQUEST_DTO.getDecisionValidUntil());

    @Nested
    @DisplayName("Тесты для метода getClientInfo")
    class GetClientInfo {

        List<LimitExpirationNotificationRequestDto> limitExpirationList = List.of(REQUEST_DTO);
        List<LimitWithClientInfoResponseDto> limitWithList = List.of(RESPONSE_DTO);

        @Test
        @DisplayName("Успешный запрос")
        void validRequest_ReturnsCorrectData() throws Exception {
            doReturn(limitWithList)
                    .when(limitService)
                    .aggregateClientData(eq(X_REQUEST_ID), eq(limitExpirationList));
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-Request-ID", X_REQUEST_ID.toString())
                            .content(objectMapper.writeValueAsString(limitExpirationList)))
                    .andExpect(status().isOk())
                    .andExpect(header().string("X-Request-ID", X_REQUEST_ID.toString()));
        }

        @Test
        @DisplayName("Ошибка сервера")
        void whenServiceThrowsException_ReturnsInternalServerError() throws Exception {
            when(limitService.aggregateClientData(any(), any())).thenThrow(new RuntimeException());

            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("X-Request-ID", X_REQUEST_ID.toString())
                            .content(objectMapper.writeValueAsString(limitExpirationList)))
                    .andExpect(status().isInternalServerError());
        }
    }

    @Nested
    @DisplayName("Тесты для метода getClientEmail")
    class GetClientEmailTest {

        private static final String URL_CLIENT_EMAIL = "/api/v1.0/orchestrator/client-email";

        private final UUID requestId1 = UUID.randomUUID();
        private final UUID requestId2 = UUID.randomUUID();

        private final ClientEmailResponseDto responseDto1 = new ClientEmailResponseDto(
                requestId1,
                "John Doe",
                UUID.randomUUID(),
                111000001000L,
                "APPROVED",
                "john.doe@example.com");

        private final ClientEmailResponseDto responseDto2 = new ClientEmailResponseDto(
                requestId2,
                "Jane Smith",
                UUID.randomUUID(),
                111000001001L,
                "PENDING",
                "jane.smith@example.com");

        @Test
        @DisplayName("Успешный запрос, возврат списка данных")
        void shouldGetClientEmailSuccessfully() throws Exception {
            List<UUID> requestIds = List.of(requestId1, requestId2);
            List<ClientEmailResponseDto> serviceResponse = List.of(responseDto1, responseDto2);

            when(limitService.getClientEmailData(any(UUID.class), eq(requestIds)))
                    .thenReturn(serviceResponse);

            mockMvc.perform(post(URL_CLIENT_EMAIL)
                            .header("X-Request-ID", UUID.randomUUID().toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestIds)))
                    .andExpect(status().isOk())
                    .andExpect(header().string("X-Request-ID", not(isEmptyOrNullString())))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].requestId").value(requestId1.toString()))
                    .andExpect(jsonPath("$[0].nameClient").value("John Doe"))
                    .andExpect(jsonPath("$[0].status").value("APPROVED"))
                    .andExpect(jsonPath("$[0].recipient").value("john.doe@example.com"))
                    .andExpect(jsonPath("$[1].requestId").value(requestId2.toString()))
                    .andExpect(jsonPath("$[1].nameClient").value("Jane Smith"))
                    .andExpect(jsonPath("$[1].status").value("PENDING"))
                    .andExpect(jsonPath("$[1].recipient").value("jane.smith@example.com"));
        }

        @Test
        @DisplayName("Некорректный UUID, возвращает 400 Bad Request")
        void shouldReturn400WhenLoanRequestIdInvalidUuid() throws Exception {
            String invalidJson = "[\"not-a-valid-uuid\"]";

            mockMvc.perform(post(URL_CLIENT_EMAIL)
                            .header("X-Request-ID", UUID.randomUUID().toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidJson))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Отсутствует тело запроса: возвращает 400")
        void shouldReturn400WhenRequestBodyIsNull() throws Exception {
            mockMvc.perform(post(URL_CLIENT_EMAIL)
                            .header("X-Request-ID", UUID.randomUUID().toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Ошибка в сервисе, возвращает 500 Internal Server Error")
        void shouldReturn500WhenServiceThrowsException() throws Exception {
            List<UUID> requestIds = List.of(requestId1);
            when(limitService.getClientEmailData(any(UUID.class), anyList()))
                    .thenThrow(new RuntimeException("Service error"));

            mockMvc.perform(post(URL_CLIENT_EMAIL)
                            .header("X-Request-ID", UUID.randomUUID().toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestIds)))
                    .andExpect(status().isInternalServerError());
        }
    }
}
