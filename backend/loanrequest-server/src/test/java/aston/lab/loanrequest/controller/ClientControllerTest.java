package aston.lab.loanrequest.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.loanrequest.configuration.constant.ExceptionMessage;
import aston.lab.loanrequest.configuration.constant.HeaderName;
import aston.lab.loanrequest.dto.ClientIdDto;
import aston.lab.loanrequest.dto.ClientLimitResponseDto;
import aston.lab.loanrequest.dto.SubRequestIdDto;
import aston.lab.loanrequest.exception.ClientNotFoundException;
import aston.lab.loanrequest.exception.FeignServerException;
import aston.lab.loanrequest.exception.InternalServerErrorException;
import aston.lab.loanrequest.service.LoanRequestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = ClientController.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanRequestService loanRequestService;

    @Autowired
    private ObjectMapper objectMapper;

    private ClientLimitResponseDto validClientLimitResponseDto;

    @BeforeEach
    void setUp() {
        validClientLimitResponseDto = ClientLimitResponseDto.builder()
                .clientName("ООО 'ИТехнологии'")
                .inn("1234567890")
                .ogrn("1234567890123")
                .formOwnership("Общество с ограниченной ответственностью")
                .okved("okvedClient")
                .approvedAmount(BigDecimal.valueOf(100_000_000))
                .remainingAmount(BigDecimal.valueOf(69_000_000))
                .approvedRate(BigDecimal.valueOf(12.6))
                .build();
    }

    @Nested
    @DisplayName("Тесты для метода getClient")
    class GetClient {

        @Test
        @DisplayName("Запрос без необходимого параметра")
        void testGetClientWithoutId() throws Exception {
            mockMvc.perform(get("/api/1.0/loanrequest-service/autofill"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Запрос с невалидным параметром")
        void testGetClientWithBadId() throws Exception {
            mockMvc.perform(get("/api/v1.0/loanrequest-service/autofill")
                            .param("clientId", "invalid"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Запрос с NotFound")
        void testGetClientNotFound() throws Exception {
            String clientId = UUID.randomUUID().toString();
            Mockito.when(loanRequestService.getClientById(Mockito.any()))
                    .thenThrow(new ClientNotFoundException("Клиент не найден"));
            mockMvc.perform(get("/api/v1.0/loanrequest-service/autofill")
                            .param("clientId", clientId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Клиент не найден"));
            verify(loanRequestService).getClientById(UUID.fromString(clientId));
        }

        @Test
        @DisplayName("Ошибка MS Client")
        void testGetClientFeignError() throws Exception {
            String clientId = UUID.randomUUID().toString();
            Mockito.when(loanRequestService.getClientById(Mockito.any()))
                    .thenThrow(new FeignServerException("Ошибка соединения с Client"));
            mockMvc.perform(get("/api/v1.0/loanrequest-service/autofill")
                            .param("clientId", clientId))
                    .andExpect(status().is5xxServerError())
                    .andExpect(jsonPath("$.message").value("Ошибка соединения с Client"));
            verify(loanRequestService).getClientById(UUID.fromString(clientId));
        }
    }

    @Nested
    @DisplayName("Тесты для метода getClientWithLimit")
    class GetClientWithLimit {

        static final String URL = "/api/v1.0/loanrequest-service/subrequest/autofill/{requestId}";

        static final UUID REQUEST_ID = UUID.randomUUID();

        @Test
        @DisplayName("Успешный ответ 200 ОК")
        void returnSubLoanAutofillResponseDto_shouldReturnOk_whenValidRequest() throws Exception {
            when(loanRequestService.getClientAndLimitById(REQUEST_ID))
                    .thenReturn(validClientLimitResponseDto);

            String responseJson = mockMvc.perform(
                            get(URL, REQUEST_ID).contentType(MediaType.APPLICATION_JSON))
                    .andExpectAll(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            ClientLimitResponseDto responseDto =
                    objectMapper.readValue(responseJson, ClientLimitResponseDto.class);

            assertEquals(validClientLimitResponseDto, responseDto);
            verify(loanRequestService, times(1)).getClientAndLimitById(REQUEST_ID);
        }

        @Test
        @DisplayName("Тест валидации 400 BadRequest)")
        void returnBadRequest_whenInvalidUuidFormat() throws Exception {
            mockMvc.perform(get(URL, "invalid"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Тест ошибки сервера 500 internalServerError)")
        void returnInternalServerError_whenServiceFails() throws Exception {
            doThrow(new InternalServerErrorException("Ошибка сервера. Повторите попытку позже"))
                    .when(loanRequestService)
                    .getClientAndLimitById(any());

            mockMvc.perform(get(URL, REQUEST_ID))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(
                            jsonPath("$.message").value("Ошибка сервера. Повторите попытку позже"));
        }
    }

    @Nested
    @DisplayName("Тесты для метода getClientIdBySubRequestId")
    class GetClientIdBySubRequestId {

        private final String URL = "/api/v1.0/loanrequest-service/request_data_client";

        private final UUID HEADER_REQUEST_ID = UUID.randomUUID();

        private final String VALID_SUB_REQUEST_ID = "1759498936356-1";

        private final SubRequestIdDto subRequestIdDto = new SubRequestIdDto(VALID_SUB_REQUEST_ID);

        private final UUID CLIENT_ID = UUID.randomUUID();

        private final ClientIdDto clientIdDto = new ClientIdDto(CLIENT_ID);

        @Test
        @DisplayName("Успешное получение clientId - 200 ok")
        void getClientIdBySubRequestId_200_ok() throws Exception {
            when(loanRequestService.getClientIdBySubRequestId(subRequestIdDto))
                    .thenReturn(clientIdDto);
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID.toString())
                            .content(objectMapper.writeValueAsString(subRequestIdDto)))
                    .andExpect(jsonPath("$.clientId").value(CLIENT_ID.toString()))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Отсутствует header X-Request-ID - 400 Bad Request")
        void getClientIdBySubRequestId_withoutHeader_400_badRequest() throws Exception {
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(subRequestIdDto)))
                    .andExpect(jsonPath("$.message").value(ExceptionMessage.HEADER_MISSING))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Невалидный subRequestId - 400 Bad Request")
        void getClientIdBySubRequestId_invalidRequestId_400_badRequest() throws Exception {
            String invalidJson =
                    """
                    {
                        "subRequestId": "invalid"
                    }
                    """;
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID.toString())
                            .content(invalidJson))
                    .andExpect(jsonPath("$.message").value(ExceptionMessage.VALIDATION_EXCEPTION))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Дочерняя заявка не найдена - 404 Not Found")
        void getClientIdBySubRequestId_404_notFound() throws Exception {
            when(loanRequestService.getClientIdBySubRequestId(subRequestIdDto))
                    .thenThrow(new NoSuchElementException());
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID.toString())
                            .content(objectMapper.writeValueAsString(subRequestIdDto)))
                    .andExpect(jsonPath("$.message")
                            .value(ExceptionMessage.CANT_FOUND_DATA_BY_REQUEST))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Ошибка сервера - 500 Internal Server Error")
        void getClientIdBySubRequestId_500_serverError() throws Exception {
            when(loanRequestService.getClientIdBySubRequestId(subRequestIdDto))
                    .thenThrow(new InternalServerErrorException("Ошибка сервера"));
            mockMvc.perform(post(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .header(HeaderName.X_REQUEST_ID, HEADER_REQUEST_ID.toString())
                            .content(objectMapper.writeValueAsString(subRequestIdDto)))
                    .andExpect(jsonPath("$.message").value("Ошибка сервера"))
                    .andExpect(status().isInternalServerError());
        }
    }
}
