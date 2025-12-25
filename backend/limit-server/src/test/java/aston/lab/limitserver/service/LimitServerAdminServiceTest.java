package aston.lab.limitserver.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.limitserver.data.constant.DecisionStatus;
import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.exception.LimitNotFoundException;
import aston.lab.limitserver.service.impl.LimitServerAdminServiceImpl;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapper;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapperImpl;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
public class LimitServerAdminServiceTest {

    @Mock
    private LoanLimitRepository repositoryMock;

    @Spy
    private LoanLimitDtoMapper converter = new LoanLimitDtoMapperImpl();

    @InjectMocks
    private LimitServerAdminServiceImpl limitService;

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
    @DisplayName("Получение лимита по UUID заявки")
    class GetLimitInfoById {

        @Test
        @DisplayName("Успешное получение лимита по UUID заявки")
        public void getLimitResponseDto_whenRequestOk() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_LIMIT));
            var waitingResponse = converter.toLimitResponseDto(LOAN_LIMIT);
            var response = limitService.getLimitInfoById(LOAN_REQUEST_ID);
            assertEquals(waitingResponse, response);
            verify(repositoryMock).findByLoanRequestId(LOAN_REQUEST_ID);
        }

        @Test
        @DisplayName("Лимит не найден")
        public void limitNotFoundException_whenLimitNotFound() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID)).thenReturn(Optional.empty());
            assertThrows(
                    LimitNotFoundException.class,
                    () -> limitService.getLimitInfoById(LOAN_REQUEST_ID));
            verify(repositoryMock).findByLoanRequestId(Mockito.any(UUID.class));
        }
    }

    @Nested
    @DisplayName("Получение информации по всем лимитам")
    class GetAllLimitInfo {

        @Test
        @DisplayName("Успешное получение информации по всем лимитам")
        public void findAll_whenRequestOk() {
            when(repositoryMock.findAll()).thenReturn(List.of(LOAN_LIMIT));
            var waitingResponse = List.of(converter.toLimitResponseDto(LOAN_LIMIT));
            var response = limitService.getAllLimitInfo();
            assertEquals(waitingResponse, response);
            verify(repositoryMock).findAll();
        }
    }

    @Nested
    @DisplayName("Удаление лимита по UUID заявки")
    class DeleteLimitInfoById {

        @Test
        @DisplayName("Успешное удаление лимита по UUID заявки")
        public void deleteLimitAndReturnResponseDto_whenRequestOk() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_LIMIT));
            var waitingResponse = converter.toLimitResponseDto(LOAN_LIMIT);
            var response = limitService.deleteLimitInfoById(LOAN_REQUEST_ID);
            assertEquals(waitingResponse, response);
            verify(repositoryMock).findByLoanRequestId(LOAN_REQUEST_ID);
            verify(repositoryMock).delete(LOAN_LIMIT);
        }

        @Test
        @DisplayName("Лимит уже удален")
        public void limitNotFoundException_whenLimitNotFound() {
            when(repositoryMock.findByLoanRequestId(LOAN_REQUEST_ID)).thenReturn(Optional.empty());
            assertThrows(
                    LimitNotFoundException.class,
                    () -> limitService.deleteLimitInfoById(LOAN_REQUEST_ID));
            verify(repositoryMock).findByLoanRequestId(Mockito.any(UUID.class));
            verify(repositoryMock, never()).delete(LOAN_LIMIT);
        }
    }
}
