package aston.lab.limitserver.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.limitserver.data.constant.DecisionStatus;
import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.DeletedTermMonthsResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.dto.MessageResponseDto;
import aston.lab.limitserver.dto.RateCancellationResponseDto;
import aston.lab.limitserver.service.impl.LimitCompensationServiceImpl;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.QueryTimeoutException;

@ExtendWith(MockitoExtension.class)
class LimitCompensationServiceTest {

    @Mock
    private LoanLimitRepository loanLimitRepository;

    @InjectMocks
    private LimitCompensationServiceImpl limitCompensationService;

    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();
    private static final UUID LIMIT_ID = UUID.randomUUID();

    private static final LoanLimit LOAN_LIMIT = LoanLimit.builder()
            .limitId(LIMIT_ID)
            .loanRequestId(LOAN_REQUEST_ID)
            .approvedAmount(BigDecimal.valueOf(10000000.00))
            .approvedRate(BigDecimal.valueOf(15))
            .remainingAmount(BigDecimal.valueOf(5000000.00))
            .decisionDate(OffsetDateTime.now(ZoneOffset.UTC))
            .decisionStatus(DecisionStatus.APPROVED)
            .decisionValidUntil(OffsetDateTime.now().plusMonths(6))
            .managerId(UUID.randomUUID())
            .build();

    @Nested
    @DisplayName("Сброс срока кредита для заявки")
    class DeleteLimitTermMonths {

        @Test
        @DisplayName("Успешная компенсация (запись в БД найдена, сброшен срок кредита)")
        public void deleteTermMonthOk_SetZero() {
            when(loanLimitRepository.updateApprovedTermMonthsToZero(LOAN_REQUEST_ID))
                    .thenReturn(1);
            DeletedTermMonthsResponseDto responseDto =
                    limitCompensationService.deleteLimitTermMonths(LOAN_REQUEST_ID);
            verify(loanLimitRepository).updateApprovedTermMonthsToZero(LOAN_REQUEST_ID);
            assertEquals(responseDto.getMessage(), "Срок кредита для заявки успешно отменен");
        }

        @Test
        @DisplayName("запись в БД не найдена (200 ОК")
        public void deleteTermMonth_NotFound() {
            when(loanLimitRepository.updateApprovedTermMonthsToZero(LOAN_REQUEST_ID))
                    .thenReturn(0);
            DeletedTermMonthsResponseDto responseDto =
                    limitCompensationService.deleteLimitTermMonths(LOAN_REQUEST_ID);
            verify(loanLimitRepository).updateApprovedTermMonthsToZero(LOAN_REQUEST_ID);
            assertEquals(responseDto.getMessage(), "Срок кредита для заявки успешно отменен");
        }
    }

    @Nested
    @DisplayName("Тесты для метода deleteLimitApprovedAmount")
    class DeleteLimitApprovedAmount {

        static final String MESSAGE_DTO = "Сумма рассчитанного кредитного лимита успешно удалена";

        @Test
        @DisplayName("Успешное удаление рассчитанного кредитного лимита 200 Ok")
        void shouldSetApprovedAmountToZero() {
            when(loanLimitRepository.updateApprovedAmountToZero(LOAN_REQUEST_ID))
                    .thenReturn(1);

            var responseDto = limitCompensationService.deleteLimitApprovedAmount(LOAN_REQUEST_ID);

            assertEquals(MESSAGE_DTO, responseDto.getMessage());

            verify(loanLimitRepository, times(1)).updateApprovedAmountToZero(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Запись в БД не найдена, возвращает 200 Ок")
        void shouldResponseOk_whenLimitNotFound() {
            when(loanLimitRepository.updateApprovedAmountToZero(LOAN_REQUEST_ID))
                    .thenReturn(0);

            var responseDto = limitCompensationService.deleteLimitApprovedAmount(LOAN_REQUEST_ID);

            assertEquals(MESSAGE_DTO, responseDto.getMessage());
            verify(loanLimitRepository, times(1)).updateApprovedAmountToZero(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера")
        void shouldThrowServerError_WhenDatabaseFails() {
            when(loanLimitRepository.updateApprovedAmountToZero(LOAN_REQUEST_ID))
                    .thenThrow(
                            new QueryTimeoutException("Ошибка сервера. Повторите попытку позже."));

            assertThrows(
                    QueryTimeoutException.class,
                    () -> limitCompensationService.deleteLimitApprovedAmount(LOAN_REQUEST_ID));

            verify(loanLimitRepository, times(1)).updateApprovedAmountToZero(LOAN_REQUEST_ID);
        }
    }

    @Nested
    @DisplayName("Компенсирующий сценарий для процентной ставки")
    class RateCompensationScenarios {

        @Test
        @DisplayName("Успешная отмена ставки")
        void shouldCancelRateSuccessfully() {
            when(loanLimitRepository.updateApprovedRateToZero(LOAN_REQUEST_ID)).thenReturn(1);
            RateCancellationResponseDto response =
                    limitCompensationService.cancelCalculateRate(LOAN_REQUEST_ID);
            assertEquals("Процентная ставка для заявки успешно отменена", response.getMessage());
        }

        @Test
        @DisplayName("Заявка не найдена - Ок")
        void shouldOkWhenLoanRequestNotFound() {
            when(loanLimitRepository.updateApprovedRateToZero(LOAN_REQUEST_ID)).thenReturn(0);
            RateCancellationResponseDto response =
                    limitCompensationService.cancelCalculateRate(LOAN_REQUEST_ID);
            assertEquals("Процентная ставка для заявки успешно отменена", response.getMessage());
        }
    }

    @Nested
    @DisplayName("Отмена обновления суммы остатка лимита")
    class ReturnCalcBalance {

        private final LoanLimitUpdateRemainingAmountRequestDto requestDto =
                LoanLimitUpdateRemainingAmountRequestDto.builder()
                        .loanRequestId(LOAN_REQUEST_ID)
                        .subRequestAmount(10000)
                        .build();

        @Test
        @DisplayName("Успешная компенсация (запись в БД найдена, сумма остатка изменена)")
        public void returnCalcBalance_success() {
            when(loanLimitRepository.rollbackRemainingAmount(
                            LOAN_REQUEST_ID, BigDecimal.valueOf(requestDto.getSubRequestAmount())))
                    .thenReturn(1);
            MessageResponseDto result = limitCompensationService.returnCalcBalance(requestDto);
            assertEquals(result.getMessage(), "Остаток лимита успешно восстановлен");
        }

        @Test
        @DisplayName("запись в БД не найдена (200 ОК")
        public void returnCalcBalance_notFound() {
            when(loanLimitRepository.rollbackRemainingAmount(
                            LOAN_REQUEST_ID, BigDecimal.valueOf(requestDto.getSubRequestAmount())))
                    .thenReturn(0);
            MessageResponseDto result = limitCompensationService.returnCalcBalance(requestDto);
            assertEquals(result.getMessage(), "Остаток лимита успешно восстановлен");
        }
    }
}
