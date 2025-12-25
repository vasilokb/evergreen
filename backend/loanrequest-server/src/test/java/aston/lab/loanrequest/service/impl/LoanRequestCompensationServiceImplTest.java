package aston.lab.loanrequest.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.loanrequest.data.constant.Status;
import aston.lab.loanrequest.data.model.LoanRequest;
import aston.lab.loanrequest.data.repository.LoanRequestRepository;
import aston.lab.loanrequest.data.repository.SubRequestRepository;
import aston.lab.loanrequest.dto.MessageResponseDto;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class LoanRequestCompensationServiceImplTest {

    @Mock
    private LoanRequestRepository loanRequestRepository;

    @Mock
    private SubRequestRepository subRequestRepository;

    @InjectMocks
    LoanRequestCompensationServiceImpl loanRequestCompensationServiceImpl;

    private static final OffsetDateTime CLOSE_DATE = OffsetDateTime.now().plusMonths(24);
    private static final UUID LOAN_REQUEST_ID = UUID.randomUUID();
    private static final LoanRequest LOAN_REQUEST = LoanRequest.builder()
            .requestId(LOAN_REQUEST_ID)
            .closeDate(CLOSE_DATE)
            .status(Status.APPROVED)
            .build();

    @Nested
    @DisplayName("Тесты для метода CancelStatusByOrchestrator")
    class CancelStatusByOrchestrator {

        ArgumentCaptor<LoanRequest> loanRequestArgumentCaptor =
                ArgumentCaptor.forClass(LoanRequest.class);

        @ParameterizedTest
        @ValueSource(
                strings = {
                    "APPROVED",
                    "CLOSED",
                    "DRAFT",
                    "PRELIMINARY_APPROVED",
                    "REJECTED_DUE_TO_EXPIRY",
                    "UNDER_REVIEW",
                    "UNDER_APPROVAL"
                })
        @DisplayName("Успешное изменение статуса")
        public void cancelStatusByOrchestrator_valid(String status) {
            when(loanRequestRepository.findById(LOAN_REQUEST_ID))
                    .thenReturn(Optional.ofNullable(LOAN_REQUEST));
            MessageResponseDto responseDto =
                    loanRequestCompensationServiceImpl.cancelStatusByOrchestrator(
                            LOAN_REQUEST_ID, status);
            verify(loanRequestRepository).save(loanRequestArgumentCaptor.capture());
            assertEquals(responseDto.getMessage(), "Статус заявки успешно изменен");
            assertEquals(loanRequestArgumentCaptor.getValue().getRequestId(), LOAN_REQUEST_ID);
            assertEquals(loanRequestArgumentCaptor.getValue().getStatus().name(), status);
            assertEquals(loanRequestArgumentCaptor.getValue().getCloseDate(), CLOSE_DATE);
        }

        @ParameterizedTest
        @ValueSource(strings = {"REJECTED_BY_BANK_INITIATIVE", "REJECTED_BY_CLIENT_INITIATIVE"})
        @DisplayName("Успешное изменение статуса и сброс CloseDate")
        public void cancelStatusByOrchestrator_validAndResetCloseDate(String status) {
            LOAN_REQUEST.setStatus(Status.valueOf(status));
            String oldStatus = Status.APPROVED.name();
            when(loanRequestRepository.findById(LOAN_REQUEST_ID))
                    .thenReturn(Optional.of(LOAN_REQUEST));
            MessageResponseDto responseDto =
                    loanRequestCompensationServiceImpl.cancelStatusByOrchestrator(
                            LOAN_REQUEST_ID, oldStatus);
            verify(loanRequestRepository).save(loanRequestArgumentCaptor.capture());
            assertEquals(responseDto.getMessage(), "Статус заявки успешно изменен");
            assertEquals(loanRequestArgumentCaptor.getValue().getRequestId(), LOAN_REQUEST_ID);
            assertEquals(loanRequestArgumentCaptor.getValue().getStatus().name(), oldStatus);
            assertNull(loanRequestArgumentCaptor.getValue().getCloseDate());
        }

        @Test
        @DisplayName("Невалидный статус")
        public void cancelStatusByOrchestrator_invalidStatus() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> loanRequestCompensationServiceImpl.cancelStatusByOrchestrator(
                            LOAN_REQUEST_ID, "Invalid"));
            verify(loanRequestRepository, never()).findById(LOAN_REQUEST_ID);
            verify(loanRequestRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Тесты для метода cancelSubRequestByOrchestrator")
    class CancelSubRequestByOrchestrator {

        ArgumentCaptor<LoanRequest> loanRequestArgumentCaptor =
                ArgumentCaptor.forClass(LoanRequest.class);

        @ParameterizedTest
        @ValueSource(
                strings = {
                    "1aeb6681-2bd1-1969-85ce-6960e7a52655",
                    "00000000-0000-4000-8000-000000000000",
                    "ffffffff-ffff-5fff-afff-ffffffffffff"
                })
        @DisplayName("Успешная отмена дочерней заявки")
        public void cancelSubRequestByOrchestrator_valid(String subRequestId) {
            UUID id = UUID.fromString(subRequestId);
            MessageResponseDto responseDto =
                    loanRequestCompensationServiceImpl.cancelSubRequestByOrchestrator(id);
            verify(subRequestRepository).deleteById(id);
            assertEquals("Дочерняя заявка успешно отменена", responseDto.getMessage());
        }
    }
}
