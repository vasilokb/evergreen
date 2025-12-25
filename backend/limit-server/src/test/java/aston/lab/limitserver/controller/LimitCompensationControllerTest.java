package aston.lab.limitserver.controller;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aston.lab.limitserver.dto.DeletedTermMonthsResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.dto.MessageResponseDto;
import aston.lab.limitserver.dto.RateCancellationResponseDto;
import aston.lab.limitserver.exception.LimitNotFoundException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;

public class LimitCompensationControllerTest extends AbstractMvcTest {

    private static final String LIMIT_SERVER_URL = "/api/v1.0/limit-service";
    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();

    private final RateCancellationResponseDto successResponse =
            new RateCancellationResponseDto("Процентная ставка для заявки успешно отменена");

    @Nested
    @DisplayName("Тесты для компенсирующего метода отмена срока кредита deleteTermMonths (SAGA)")
    class DeleteTermMonths {

        private static final String TERM_URL = LIMIT_SERVER_URL + "/term";

        @Test
        @DisplayName("Успешная отмена (200-OK)")
        void deleteTermMonths_whenRequestIsOk() throws Exception {
            DeletedTermMonthsResponseDto responseDto = DeletedTermMonthsResponseDto.builder()
                    .message("Срок кредита для заявки успешно отменен")
                    .build();
            when(limitCompensationService.deleteLimitTermMonths(LOAN_REQUEST_ID))
                    .thenReturn(responseDto);
            mockMvc.perform(delete(TERM_URL).param("loanRequestId", LOAN_REQUEST_ID.toString()))
                    .andExpect(status().isOk())
                    .andExpect(
                            jsonPath("$.message").value("Срок кредита для заявки успешно отменен"));
            verify(limitCompensationService).deleteLimitTermMonths(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Невалидный loanRequestId (400-Bad Request)")
        void deleteTermMonths_whenInvalidId() throws Exception {

            mockMvc.perform(delete(TERM_URL).param("loanRequestId", "invalid_id"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
            verify(limitCompensationService, never()).deleteLimitTermMonths(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Ошибка на стороне сервера (500-Internal Server Error)")
        void deleteTermMonths_whenServerError() throws Exception {
            when(limitCompensationService.deleteLimitTermMonths(LOAN_REQUEST_ID))
                    .thenThrow(new RuntimeException());
            mockMvc.perform(delete(TERM_URL).param("loanRequestId", LOAN_REQUEST_ID.toString()))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку позже."));
            verify(limitCompensationService).deleteLimitTermMonths(LOAN_REQUEST_ID);
        }
    }

    @Nested
    @DisplayName("Тесты для метода deleteApprovedAmount")
    class DeleteApprovedAmount {

        static final String URL = "/api/v1.0/limit-service/limit";

        final MessageResponseDto responseDto = MessageResponseDto.builder()
                .message("Сумма рассчитанного кредитного лимита успешно удалена")
                .build();

        @Test
        @DisplayName("Успешное удаление 200 ok")
        void shouldReturnSuccess_whenResponseOk() throws Exception {
            when(limitCompensationService.deleteLimitApprovedAmount(LOAN_REQUEST_ID))
                    .thenReturn(responseDto);

            mockMvc.perform(delete(URL)
                            .param("loanRequestId", LOAN_REQUEST_ID.toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Сумма рассчитанного кредитного лимита успешно удалена"));

            verify(limitCompensationService).deleteLimitApprovedAmount(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Некорректный UUID - BadRequest 400")
        void shouldReturnBadRequest_whenInvalidUuid() throws Exception {
            mockMvc.perform(delete(URL)
                            .param("loanRequestId", "invalid")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Лимит не найден - NotFound 404")
        void shouldReturnNotFound_whenLimitNotExists() throws Exception {
            when(limitCompensationService.deleteLimitApprovedAmount(LOAN_REQUEST_ID))
                    .thenThrow(new LimitNotFoundException("Лимит не найден."));

            mockMvc.perform(delete(URL)
                            .param("loanRequestId", LOAN_REQUEST_ID.toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());

            verify(limitCompensationService).deleteLimitApprovedAmount(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера - InternalServerError 500")
        void shouldReturnInternalServerError_whenUnexpectedError() throws Exception {
            when(limitCompensationService.deleteLimitApprovedAmount(LOAN_REQUEST_ID))
                    .thenThrow(new RuntimeException());

            mockMvc.perform(delete(URL)
                            .param("loanRequestId", LOAN_REQUEST_ID.toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку позже."));

            verify(limitCompensationService).deleteLimitApprovedAmount(LOAN_REQUEST_ID);
        }
    }

    @Nested
    @DisplayName("Компенсирующий сценарий для процентной ставки")
    class CancelRateCalculation {

        private static final String BASE_URL = "/api/v1.0/limit-service/rate";

        @Test
        @DisplayName("Успешная отмена ставки")
        void shouldReturnSuccessResponse() throws Exception {
            when(limitCompensationService.cancelCalculateRate(LOAN_REQUEST_ID))
                    .thenReturn(successResponse);

            mockMvc.perform(delete(BASE_URL)
                            .param("id", LOAN_REQUEST_ID.toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value(successResponse.getMessage()));

            verify(limitCompensationService).cancelCalculateRate(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Заявка не найдена - возвращает 404")
        void shouldReturnNotFoundWhenLoanRequestNotExists() throws Exception {
            when(limitCompensationService.cancelCalculateRate(LOAN_REQUEST_ID))
                    .thenThrow(new LimitNotFoundException("Заявка не найдена."));

            mockMvc.perform(delete(BASE_URL)
                            .param("id", LOAN_REQUEST_ID.toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Некорректный UUID - возвращает 400")
        void shouldReturnBadRequestWhenInvalidUuid() throws Exception {
            mockMvc.perform(delete(BASE_URL)
                            .param("id", "invalid-uuid")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера - возвращает 500")
        void shouldReturnInternalServerErrorWhenUnexpectedError() throws Exception {
            when(limitCompensationService.cancelCalculateRate(LOAN_REQUEST_ID))
                    .thenThrow(new RuntimeException("Unexpected error"));

            mockMvc.perform(delete(BASE_URL)
                            .param("id", LOAN_REQUEST_ID.toString())
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку позже."));
        }
    }

    @Nested
    @DisplayName(
            "Тесты для компенсирующего метода отмена обновления суммы остатка лимита returnBalanceLoanLimit "
                    + "(SAGA 1.2)")
    class ReturnBalanceLoanLimit {

        private static final String BASE_URL = LIMIT_SERVER_URL + "/return-balance";

        private static final LoanLimitUpdateRemainingAmountRequestDto DTO =
                LoanLimitUpdateRemainingAmountRequestDto.builder()
                        .loanRequestId(LOAN_REQUEST_ID)
                        .subRequestAmount(1000000)
                        .build();

        @Test
        @DisplayName("Успешная отмена - 200 ОК")
        void shouldReturnSuccessResponse() throws Exception {
            when(limitCompensationService.returnCalcBalance(DTO))
                    .thenReturn(new MessageResponseDto("Остаток лимита" + " успешно восстановлен"));
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(DTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Остаток лимита успешно восстановлен"));
        }

        @ParameterizedTest
        @ValueSource(
                strings = {
                    """
                        {"loanRequestId": "550e8400-e29b-41d4-a716-446655440000",
                         "subRequestAmount": "1"}
                        """,
                    """
                        {"loanRequestId": "550e8400-e29b-41d4-a716-446655440000",
                         "subRequestAmount": "10000000000000000000"}
                        """,
                    """
                        {"loanRequestId": "invalid-uuid",
                         "subRequestAmount": "1000000"}
                        """,
                    """
                        {"loanRequestId": "550e8400-e29b-41d4-a716-446655440000",
                         "subRequestAmount": "invalid-amount"}
                        """,
                })
        @DisplayName("Ошибка валидации - 400 Bad Request")
        void shouldReturnInvalidError(String request) throws Exception {
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(request))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Некорректный запрос. Проверьте параметры."));
        }

        @Test
        @DisplayName("Ошибка сервера - 500 Internal Server Error")
        void shouldReturnNotFound() throws Exception {
            when(limitCompensationService.returnCalcBalance(DTO))
                    .thenThrow(new RuntimeException("Internal Server Error"));
            mockMvc.perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(DTO)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message")
                            .value("Ошибка сервера. Повторите попытку позже."));
        }
    }
}
