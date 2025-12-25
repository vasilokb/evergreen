package aston.lab.limitserver.service;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.limitserver.data.constant.DecisionStatus;
import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.DecisionStatusRequestDto;
import aston.lab.limitserver.dto.DecisionStatusResponseDto;
import aston.lab.limitserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.limitserver.dto.LoanRequestIdsDto;
import aston.lab.limitserver.exception.LimitNotFoundException;
import aston.lab.limitserver.service.impl.LimitServerServiceImpl;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapper;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapperImpl;
import jakarta.persistence.EntityNotFoundException;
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
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

@ExtendWith(MockitoExtension.class)
class LimitServerServiceTest {

    @Mock
    private LoanLimitRepository repositoryMock;

    @Mock
    private StatusService statusService;

    @Mock
    private MessageSource messageSource;

    @Spy
    private LoanLimitDtoMapper converter = new LoanLimitDtoMapperImpl();

    @InjectMocks
    private LimitServerServiceImpl limitService;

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

    private static final DecisionStatusRequestDto STATUS_REQUEST_DTO =
            DecisionStatusRequestDto.builder()
                    .loanRequestId(LOAN_REQUEST_ID)
                    .decisionStatus(DecisionStatus.APPROVED)
                    .build();

    @Nested
    @DisplayName("Получение списка лимитов по списку UUID заявок")
    class GetLimitInfoByLoanRequestId {

        @Test
        @DisplayName("Успешное получение списка лимитов по списку заявок")
        public void getListOfLimitInfoOk_whenRequestIsOk() {
            when(repositoryMock.findAllByLoanRequestIdIn(List.of(LOAN_REQUEST_ID)))
                    .thenReturn(List.of(LOAN_LIMIT));
            LoanRequestIdsDto requestIds = LoanRequestIdsDto.builder()
                    .loanRequestId(List.of(LOAN_REQUEST_ID))
                    .build();
            var waitingResponse = List.of(converter.toLimitInfoResponseDto(LOAN_LIMIT));
            var response = limitService.getLimitInfoByLoanRequestId(requestIds);
            assertEquals(waitingResponse, response);
            verify(repositoryMock).findAllByLoanRequestIdIn(List.of(LOAN_REQUEST_ID));
        }
    }

    @Nested
    @DisplayName("Изменение статуса лимита")
    class ChangeStatus {

        @Test
        @DisplayName("Успешное изменение и возврат ответа")
        public void patchStatusOk_whenRequestOk() {
            when(repositoryMock.findByLoanRequestId(any(UUID.class)))
                    .thenReturn(Optional.of(LOAN_LIMIT));
            doNothing().when(statusService).updateStatus(LOAN_LIMIT);
            DecisionStatusResponseDto waitingResponse = DecisionStatusResponseDto.builder()
                    .decisionStatus("APPROVED")
                    .message("Статус лимита успешно изменен")
                    .build();
            DecisionStatusResponseDto response = limitService.changeStatus(STATUS_REQUEST_DTO);
            assertEquals(waitingResponse, response);
            verify(repositoryMock).findByLoanRequestId(any(UUID.class));
        }

        @Test
        @DisplayName("Обработка отсутствия лимита в БД")
        public void limitNotFoundException_whenLimitNotFound() {
            when(repositoryMock.findByLoanRequestId(any(UUID.class))).thenReturn(Optional.empty());
            assertThrows(
                    LimitNotFoundException.class,
                    () -> limitService.changeStatus(STATUS_REQUEST_DTO));
            verify(repositoryMock).findByLoanRequestId(any(UUID.class));
        }
    }

    @Nested
    @DisplayName("Получение конкретной информации о лимите")
    class LimitGetSpecificInfo {

        @Test
        @DisplayName("Успешное получение информации о лимите")
        void getLimitInfo_ShouldReturnDto_WhenLimitExists() {
            LimitSpecificInfoResponseDto expectedDto = new LimitSpecificInfoResponseDto();
            when(repositoryMock.findById(LIMIT_ID)).thenReturn(Optional.of(LOAN_LIMIT));
            when(converter.toLimitSpecificInfoResponseDto(LOAN_LIMIT)).thenReturn(expectedDto);
            LimitSpecificInfoResponseDto result = limitService.getLimitInfo(LIMIT_ID);

            assertNotNull(result);
            assertEquals(expectedDto, result);
            verify(repositoryMock).findById(LIMIT_ID);
            verify(converter).toLimitSpecificInfoResponseDto(LOAN_LIMIT);
        }

        @Test
        @DisplayName("Информация о лимите не найдена")
        public void limitNotFoundException_whenLimitNotFound() {
            when(repositoryMock.findById(LIMIT_ID)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> {
                        limitService.getLimitInfo(LIMIT_ID);
                    })
                    .isInstanceOf(EntityNotFoundException.class);
        }
    }
}
