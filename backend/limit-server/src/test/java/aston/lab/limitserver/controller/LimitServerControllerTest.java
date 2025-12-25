package aston.lab.limitserver.controller;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.limitserver.config.constant.ExceptionMessage;
import aston.lab.limitserver.config.constant.HeaderName;
import aston.lab.limitserver.data.constant.DecisionStatus;
import aston.lab.limitserver.dto.ApprovedAmountResponseDto;
import aston.lab.limitserver.dto.ApprovedRateResponseDto;
import aston.lab.limitserver.dto.ApprovedTermMonthsResponseDto;
import aston.lab.limitserver.dto.DecisionStatusRequestDto;
import aston.lab.limitserver.dto.DecisionStatusResponseDto;
import aston.lab.limitserver.dto.LimitInfoResponseDto;
import aston.lab.limitserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.limitserver.dto.LoanLimitRemainingAmountResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.dto.LoanRequestIdDto;
import aston.lab.limitserver.dto.LoanRequestIdsDto;
import aston.lab.limitserver.exception.LimitAlreadyExistsException;
import aston.lab.limitserver.exception.LimitNotFoundException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.springframework.http.MediaType;

public class LimitServerControllerTest extends AbstractMvcTest {

    private static final String LIMIT_SERVER_URL = "/api/v1.0/limit-service";
    private static final String RATE_URL = LIMIT_SERVER_URL + "/rate";
    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();
    private static final UUID LIMIT_ID = UUID.randomUUID();

    private static final LoanRequestIdDto LOAN_REQUEST_UUID_REQUEST_DTO =
            new LoanRequestIdDto(LOAN_REQUEST_ID);

    LimitSpecificInfoResponseDto LIMIT_SPECIFIC_INFO_RESPONSE_DTO =
            LimitSpecificInfoResponseDto.builder()
                    .loanRequestId(LOAN_REQUEST_ID)
                    .approvedAmount(10000000.0)
                    .approvedTermMonths(12)
                    .approvedRate(13.0)
                    .build();

    private static final LimitInfoResponseDto LIMIT_INFO_RESPONSE_DTO =
            LimitInfoResponseDto.builder()
                    .limitId(UUID.randomUUID())
                    .loanRequestId(LOAN_REQUEST_ID)
                    .approvedAmount(BigDecimal.valueOf(50000000).intValueExact())
                    .approvedTermMonths(36)
                    .remainingAmount(BigDecimal.valueOf(30000000).intValueExact())
                    .approvedRate(13.00)
                    .build();

    @Nested
    @DisplayName("Выполнить автоматический расчет лимита по UUID заявки")
    class GetCalculatedLimitById {

        @Test
        @DisplayName("Успешный расчет лимита по UUID заявки")
        void returnsCalculatedLimitResponseDto_whenCalculationLimitIsOK() throws Exception {
            ApprovedAmountResponseDto responseDto = new ApprovedAmountResponseDto(50000000);
            Mockito.when(calculateLimitService.calculateLimit(LOAN_REQUEST_ID))
                    .thenReturn(responseDto);
            String responseJson = mockMvc.perform(post(LIMIT_SERVER_URL + "/calculate-limit")
                            .content(objectMapper.writeValueAsString(LOAN_REQUEST_UUID_REQUEST_DTO))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ApprovedAmountResponseDto response =
                    objectMapper.readValue(responseJson, ApprovedAmountResponseDto.class);
            assertEquals(responseDto, response);
        }

        @Test
        @DisplayName("Лимит уже рассчитан")
        void returnsBadRequest_whenCalculationLimitIsAlreadyExists() throws Exception {
            Mockito.when(calculateLimitService.calculateLimit(LOAN_REQUEST_ID))
                    .thenThrow(new LimitAlreadyExistsException("Лимит уже существует"));
            mockMvc.perform(post(LIMIT_SERVER_URL + "/calculate-limit")
                            .content(objectMapper.writeValueAsString(LOAN_REQUEST_UUID_REQUEST_DTO))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Лимит уже существует"));
        }

        @ParameterizedTest
        @ValueSource(strings = {"{ }", "", "{\"loanRequestId\" : \"неправильный UUID\" }"})
        @DisplayName("Запрос c некорректными параметрами")
        public void returnsBadRequest_whenRequestIncorrect(String requestBody) throws Exception {
            mockMvc.perform(post(LIMIT_SERVER_URL + "/calculate-limit")
                            .content(requestBody)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }
    }

    @Nested
    @DisplayName("Получить информацию о лимитах по списку UUID заявок на кредит")
    class GetLimitInfoByLoanRequestIds {

        @Test
        @DisplayName("Успешный поиск лимитов по списку UUID заявок")
        void returnsListOfLimitInfoResponseDto_whenGetLimitInfoByLoanRequestIdsIsOK()
                throws Exception {
            LoanRequestIdsDto requestDto = new LoanRequestIdsDto(List.of(LOAN_REQUEST_ID));
            List<LimitInfoResponseDto> listOfLimitInfo = List.of(LIMIT_INFO_RESPONSE_DTO);
            Mockito.when(limitServerService.getLimitInfoByLoanRequestId(requestDto))
                    .thenReturn(listOfLimitInfo);
            String responseJson = mockMvc.perform(post(LIMIT_SERVER_URL + "/limit")
                            .content(objectMapper.writeValueAsString(requestDto))
                            .contentType(MediaType.APPLICATION_JSON)
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            List<LimitInfoResponseDto> response = Arrays.asList(
                    objectMapper.readValue(responseJson, LimitInfoResponseDto[].class));
            assertEquals(listOfLimitInfo, response);
        }
    }

    @Nested
    @DisplayName("Расчет одобренного срока лимита")
    class getCalculatedTermMonthsById {

        private final UUID xSagaId = UUID.randomUUID();

        @Test
        @DisplayName("Успешный расчет срока лимита по UUID заявки - 200 Ok")
        void returnsApprovedTermMonthsResponseDto_whenCalculationIsOK() throws Exception {
            ApprovedTermMonthsResponseDto responseDto = new ApprovedTermMonthsResponseDto(12);
            Mockito.when(calculateLimitService.calculateTermMonth(LOAN_REQUEST_ID))
                    .thenReturn(responseDto);
            String responseJson = mockMvc.perform(post(LIMIT_SERVER_URL + "/calculate-term")
                            .header(HeaderName.X_SAGA_ID, xSagaId.toString())
                            .content(objectMapper.writeValueAsString(LOAN_REQUEST_UUID_REQUEST_DTO))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HeaderName.X_SAGA_ID, xSagaId.toString()))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ApprovedTermMonthsResponseDto response =
                    objectMapper.readValue(responseJson, ApprovedTermMonthsResponseDto.class);
            assertEquals(responseDto, response);
        }

        @Test
        @DisplayName("Невозможно рассчитать срок лимита, так как не рассчитан лимит - 404 NotFound")
        void returnsNotFound_whenLimitIsNotFound() throws Exception {
            Mockito.when(calculateLimitService.calculateTermMonth(Mockito.any()))
                    .thenThrow(new LimitNotFoundException("Данные не найдены."));
            mockMvc.perform(post(LIMIT_SERVER_URL + "/calculate-term")
                            .header(HeaderName.X_SAGA_ID, xSagaId.toString())
                            .content(objectMapper.writeValueAsString(LOAN_REQUEST_UUID_REQUEST_DTO))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value(ExceptionMessage.CANT_FOUND_DATA_BY_REQUEST));
            verify(calculateLimitService).calculateTermMonth(LOAN_REQUEST_ID);
        }

        @ParameterizedTest
        @ValueSource(strings = {"{ }", "", "{\"loanRequestId\" : \"неправильный UUID\" }"})
        @DisplayName("Запрос c некорректными параметрами - 400 BadRequest")
        public void returnsBadRequest_whenRequestIncorrect(String requestBody) throws Exception {
            mockMvc.perform(post(LIMIT_SERVER_URL + "/calculate-term")
                            .header(HeaderName.X_SAGA_ID, xSagaId.toString())
                            .content(requestBody)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(ExceptionMessage.INVALID_REQUEST));
        }

        @Test
        @DisplayName("Отсутствует header - 400 BadRequest")
        void returnsApprovedTermMonthsResponseDto_whenHeaderIsMissing() throws Exception {
            mockMvc.perform(post(LIMIT_SERVER_URL + "/calculate-term")
                            .content(objectMapper.writeValueAsString(LOAN_REQUEST_UUID_REQUEST_DTO))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(ExceptionMessage.HEADER_MISSING));
        }

        @Test
        @DisplayName("Невалидный header - 400 BadRequest")
        void returnsApprovedTermMonthsResponseDto_whenHeaderIsInvalid() throws Exception {
            mockMvc.perform(post(LIMIT_SERVER_URL + "/calculate-term")
                            .header(HeaderName.X_SAGA_ID, "invalid")
                            .content(objectMapper.writeValueAsString(LOAN_REQUEST_UUID_REQUEST_DTO))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(ExceptionMessage.INVALID_REQUEST));
        }
    }

    @Nested
    @DisplayName("Выполнить автоматический расчет процентной ставки по UUID заявки")
    class GetApprovedRateByLoanRequestId {

        private final UUID SAGA_ID = UUID.randomUUID();

        @Test
        @DisplayName("Успешный расчет процентной ставки по лимиту на основании UUID заявки")
        void returnsApprovedRateResponseDto_whenLimitExists() throws Exception {
            ApprovedRateResponseDto responseDto = new ApprovedRateResponseDto(LOAN_REQUEST_ID, 10);
            Mockito.when(calculateLimitService.calculateRate(LOAN_REQUEST_ID))
                    .thenReturn(responseDto);
            String responseJson = mockMvc.perform(post(RATE_URL)
                            .header("X-Saga-ID", SAGA_ID)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("loanRequestId", LOAN_REQUEST_ID)))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            ApprovedRateResponseDto response =
                    objectMapper.readValue(responseJson, ApprovedRateResponseDto.class);
            assertEquals(responseDto, response);
        }

        @Test
        @DisplayName("Ошибка при соединении с базой данных")
        void returnsInternalServerError_whenRepositoryThrowsException() throws Exception {
            Mockito.when(calculateLimitService.calculateRate(LOAN_REQUEST_ID))
                    .thenThrow(new RuntimeException());
            mockMvc.perform(post(RATE_URL)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("loanRequestId", LOAN_REQUEST_ID)))
                            .header("X-Saga-ID", SAGA_ID)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку позже."));
        }

        @Test
        @DisplayName("Ошибка при отсутствии в базе данных лимита по UUID заявки")
        void returnsBadRequest_whenNoSuchLimitInDatabase() throws Exception {
            Mockito.when(calculateLimitService.calculateRate(LOAN_REQUEST_ID))
                    .thenThrow(new LimitNotFoundException(
                            "Некорректный запрос. Проверьте параметры."));
            mockMvc.perform(post(RATE_URL)
                            .header("X-Saga-ID", SAGA_ID)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("loanRequestId", LOAN_REQUEST_ID)))
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @ParameterizedTest
        @ValueSource(strings = {"{ }", "", "{\"loanRequestId\" : \"неправильный UUID\" }"})
        @DisplayName("Запрос c некорректными параметрами")
        public void returnsBadRequest_whenRequestIncorrect(String requestBody) throws Exception {
            mockMvc.perform(post(RATE_URL)
                            .header("X-Saga-ID", SAGA_ID)
                            .content(requestBody)
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }
    }

    @Nested
    @DisplayName("Изменение статуса лимита")
    class ChangeStatus {

        @Test
        @DisplayName("Успешное обновление статуса лимита")
        void changeStatusOk_whenRequestIsOk() throws Exception {
            DecisionStatusRequestDto requestDto = DecisionStatusRequestDto.builder()
                    .loanRequestId(LOAN_REQUEST_ID)
                    .decisionStatus(DecisionStatus.APPROVED)
                    .build();
            DecisionStatusResponseDto responseDto = DecisionStatusResponseDto.builder()
                    .message("Статус лимита успешно изменен")
                    .decisionStatus("APPROVED")
                    .build();
            Mockito.when(limitServerService.changeStatus(requestDto)).thenReturn(responseDto);
            String requestBody = objectMapper.writeValueAsString(requestDto);
            String responseJson = mockMvc.perform(patch(LIMIT_SERVER_URL + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            DecisionStatusResponseDto response =
                    objectMapper.readValue(responseJson, DecisionStatusResponseDto.class);
            assertEquals(responseDto, response);
        }

        @ParameterizedTest
        @ValueSource(
                strings = {
                    "{ }",
                    "",
                    "{\"loanRequestId\" : \"84f3ee04-96f1-4c9c-993c-3ca3bf0907d1\"}",
                    "{\"decisionStatus\": \"APPROVED\"}",
                    "{\"loanRequestId\" : \"неправильный UUID\", \"decisionStatus\": \"APPROVED\" }",
                    "{\"loanRequestId\" : \"84f3ee04-96f1-4c9c-993c-3ca3bf0907d1\", \"decisionStatus\": \"некорректный\"}"
                })
        @DisplayName("Не передан ID")
        void returnsBadRequest_whenRequestIncorrect(String requestBody) throws Exception {
            mockMvc.perform(patch(LIMIT_SERVER_URL + "/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }
    }

    @Nested
    @DisplayName("Обновление остатка по лимиту")
    class UpdateBalanceLoanLimit {

        @Test
        @DisplayName("Успешное обновление остатка по лимиту")
        void updateBalanceOk_whenRequestIsOk() throws Exception {
            LoanLimitUpdateRemainingAmountRequestDto requestDto =
                    LoanLimitUpdateRemainingAmountRequestDto.builder()
                            .loanRequestId(LOAN_REQUEST_ID)
                            .subRequestAmount(20000000)
                            .build();
            LoanLimitRemainingAmountResponseDto responseDto =
                    LoanLimitRemainingAmountResponseDto.builder()
                            .loanRequestId(LOAN_REQUEST_ID)
                            .remainingAmount(40000000)
                            .build();
            Mockito.when(calculateLimitService.calculateAmountSubRequest(requestDto))
                    .thenReturn(responseDto);
            String requestBody = objectMapper.writeValueAsString(requestDto);
            String responseJson = mockMvc.perform(patch(LIMIT_SERVER_URL + "/calc-balance")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            LoanLimitRemainingAmountResponseDto response =
                    objectMapper.readValue(responseJson, LoanLimitRemainingAmountResponseDto.class);
            assertEquals(responseDto, response);
        }

        @ParameterizedTest
        @ValueSource(
                strings = {
                    "{ }",
                    "",
                    "{\"loanRequestId\" : \"84f3ee04-96f1-4c9c-993c-3ca3bf0907d1\"}",
                    "{\"subRequestAmount\": 20000000 }",
                    "{\"loanRequestId\" : \"неправильный UUID\", \"subRequestAmount\": 20000000 }",
                    "{\"loanRequestId\" : \"84f3ee04-96f1-4c9c-993c-3ca3bf0907d1\", \"subRequestAmount\": 10 }"
                })
        @DisplayName("Запрос с некорректными параметрами")
        void returnsBadRequest_whenRequestIncorrect(String requestBody) throws Exception {
            mockMvc.perform(patch(LIMIT_SERVER_URL + "/calc-balance")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }
    }

    @Nested
    @DisplayName("Получение конкретной информации о лимите")
    class LimitGetSpecificInfo {

        @Test
        @DisplayName("Успешное получение информации о лимите")
        void returnsLimitSpecificInfoResponseDto_whenLimitExists() throws Exception {
            when(limitServerService.getLimitInfo(LIMIT_ID))
                    .thenReturn(LIMIT_SPECIFIC_INFO_RESPONSE_DTO);
            String responseJson = mockMvc.perform(get("/api/v1.0/limit-service/{limitId}", LIMIT_ID)
                            .header("X-Request-ID", UUID.randomUUID().toString())
                            .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            LimitSpecificInfoResponseDto response =
                    objectMapper.readValue(responseJson, LimitSpecificInfoResponseDto.class);

            assertThat(response)
                    .usingRecursiveComparison()
                    .isEqualTo(LIMIT_SPECIFIC_INFO_RESPONSE_DTO);
        }

        @Test
        @DisplayName("Лимит не найден — возвращается 404")
        void returnsNotFound_whenLimitDoesNotExist() throws Exception {
            when(limitServerService.getLimitInfo(LIMIT_ID))
                    .thenThrow(new LimitNotFoundException("Лимит с ID " + LIMIT_ID + " не найден"));

            mockMvc.perform(get("/api/v1.0/limit-service/{limitId}", LIMIT_ID)
                            .header("X-Request-ID", UUID.randomUUID().toString()))
                    .andExpect(status().isNotFound())
                    .andExpect(
                            jsonPath("$.message").value("Лимит с ID " + LIMIT_ID + " не найден"));
        }

        @Test
        @DisplayName("Некорректное значение заголовка X-Request-ID — возвращается 400")
        void returnsBadRequest_whenRequestIdHeaderIsInvalid() throws Exception {
            mockMvc.perform(get("/api/v1.0/limit-service/{limitId}", LIMIT_ID)
                            .header("X-Request-ID", "некорректный-uuid"))
                    .andExpect(status().isBadRequest());
        }
    }
}
