package aston.lab.limitserver.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.limitserver.data.constant.DecisionStatus;
import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.exception.LimitAlreadyExistsException;
import aston.lab.limitserver.exception.LimitNotFoundException;
import aston.lab.limitserver.service.impl.CalculateRandomLimitServiceImpl;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapper;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapperImpl;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CalculateLimitServiceTest {

    @Mock
    private LoanLimitRepository repositoryMock;

    @Mock
    private StatusService statusService;

    @Spy
    private LoanLimitDtoMapper converter = new LoanLimitDtoMapperImpl();

    @InjectMocks
    private CalculateRandomLimitServiceImpl limitService;

    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();
    private static final UUID LIMIT_ID = UUID.randomUUID();
    private static LoanLimit LOAN_LIMIT;

    @BeforeEach
    void initLimit() {
        LOAN_LIMIT = LoanLimit.builder()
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
    }

    @Nested
    @DisplayName("Автоматический расчет лимита по UUID заявки")
    class CalculateLimit {

        @Test
        @DisplayName("Успешный расчет лимита по UUID заявки")
        public void calculateLimitOk_whenRequestOk() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID)).thenReturn(Optional.empty());
            when(repositoryMock.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
            doNothing().when(statusService).updateStatus(any());
            var response = limitService.calculateLimit(LOAN_REQUEST_ID);
            assertNotNull(response);
            assertNotNull(response.getApprovedAmount());
            assertTrue(response.getApprovedAmount() >= 1000000);
            verify(repositoryMock).findByLoanRequestId(LOAN_REQUEST_ID);
            verify(repositoryMock).save(any());
        }

        @Test
        @DisplayName("Рассчитать лимит невозможно, так как он уже рассчитан")
        public void limitAlreadyExistsException_whenLimitAlreadyExists() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_LIMIT));
            assertThrows(
                    LimitAlreadyExistsException.class,
                    () -> limitService.calculateLimit(LOAN_REQUEST_ID));
            verify(repositoryMock).findByLoanRequestId(Mockito.any(UUID.class));
            verify(repositoryMock, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Автоматический расчет срока лимита по UUID заявки")
    class CalculateTermMonth {

        @Test
        @DisplayName("Успешный расчет срока лимита по UUID заявки")
        public void calculateTermMonthOk_whenRequestOk() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_LIMIT));
            when(repositoryMock.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
            var response = limitService.calculateTermMonth(LOAN_REQUEST_ID);
            assertNotNull(response);
            assertNotNull(response.getApprovedTermMonths());
            assertTrue(response.getApprovedTermMonths() >= 12
                    && response.getApprovedTermMonths() <= 120);
            verify(repositoryMock).findByLoanRequestId(LOAN_REQUEST_ID);
            verify(repositoryMock).save(any());
        }

        @Test
        @DisplayName("Рассчитать срок лимита невозможно, так как нет лимита")
        public void limitNotFoundException_whenLimitNotFound() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID)).thenReturn(Optional.empty());
            assertThrows(
                    LimitNotFoundException.class,
                    () -> limitService.calculateTermMonth(LOAN_REQUEST_ID));
            verify(repositoryMock).findByLoanRequestId(Mockito.any(UUID.class));
            verify(repositoryMock, never()).save(any());
        }

        @Test
        @DisplayName("Успешный сценарий - срок кредита уже рассчитан")
        public void calculateTermMonthOk_whenAlreadyCalculated() {
            Integer APPROVED_TERM_MONTHS = 12;
            LOAN_LIMIT.setApprovedTermMonths(APPROVED_TERM_MONTHS);
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_LIMIT));
            var response = limitService.calculateTermMonth(LOAN_REQUEST_ID);
            assertNotNull(response);
            assertNotNull(response.getApprovedTermMonths());
            assertEquals(response.getApprovedTermMonths(), APPROVED_TERM_MONTHS);
            verify(repositoryMock).findByLoanRequestId(LOAN_REQUEST_ID);
            verify(repositoryMock, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Автоматический расчет ставки лимита по UUID заявки")
    class CalculateRate {

        @Test
        @DisplayName("Успешный расчет процентной ставки лимита по UUID заявки")
        public void calculateRateOk_whenRequestOk() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_LIMIT));
            when(repositoryMock.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
            var response = limitService.calculateRate(LOAN_REQUEST_ID);
            assertNotNull(response);
            assertNotNull(response.getApprovedRate());
            assertTrue(response.getApprovedRate() > 0);
            verify(repositoryMock).findByLoanRequestId(LOAN_REQUEST_ID);
            verify(repositoryMock).save(any());
        }

        @Test
        @DisplayName("Рассчитать процентную ставку лимита невозможно, так как нет лимита")
        public void limitNotFoundException_whenLimitNotFound() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID)).thenReturn(Optional.empty());
            assertThrows(
                    LimitNotFoundException.class,
                    () -> limitService.calculateRate(LOAN_REQUEST_ID));
            verify(repositoryMock).findByLoanRequestId(Mockito.any(UUID.class));
            verify(repositoryMock, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Автоматический расчет остатка лимита")
    class CalculateAmountSubRequest {

        @Test
        @DisplayName("Успешный расчет процентной ставки лимита по UUID заявки")
        public void calculateRateOk_whenRequestOk() {
            int subRequestAmount = 1000000;
            int waitingResult = LOAN_LIMIT
                    .getRemainingAmount()
                    .subtract(BigDecimal.valueOf(subRequestAmount))
                    .intValue();
            LoanLimitUpdateRemainingAmountRequestDto requestDto =
                    LoanLimitUpdateRemainingAmountRequestDto.builder()
                            .loanRequestId(LOAN_REQUEST_ID)
                            .subRequestAmount(subRequestAmount)
                            .build();
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_LIMIT));
            when(repositoryMock.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
            var response = limitService.calculateAmountSubRequest(requestDto);
            assertNotNull(response);
            assertNotNull(response.getRemainingAmount());
            assertEquals(waitingResult, response.getRemainingAmount());
            verify(repositoryMock).findByLoanRequestId(LOAN_REQUEST_ID);
            verify(repositoryMock).save(any());
        }

        @Test
        @DisplayName("Рассчитать остаток лимита невозможно, так как нет лимита")
        public void limitNotFoundException_whenLimitNotFound() {
            LoanLimitUpdateRemainingAmountRequestDto requestDto =
                    LoanLimitUpdateRemainingAmountRequestDto.builder()
                            .loanRequestId(LOAN_REQUEST_ID)
                            .subRequestAmount(1000000)
                            .build();
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID)).thenReturn(Optional.empty());
            assertThrows(
                    LimitNotFoundException.class,
                    () -> limitService.calculateAmountSubRequest(requestDto));
            verify(repositoryMock).findByLoanRequestId(Mockito.any(UUID.class));
            verify(repositoryMock, never()).save(any());
        }
    }
}
