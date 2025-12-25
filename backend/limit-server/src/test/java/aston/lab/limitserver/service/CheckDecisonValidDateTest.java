package aston.lab.limitserver.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.limitserver.data.repository.LoanLimitRepository;
import aston.lab.limitserver.dto.feign.UpdateStatusesDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import aston.lab.limitserver.service.impl.SchedulerLimitServiceImpl;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;

@ExtendWith(MockitoExtension.class)
@EnableScheduling
public class CheckDecisonValidDateTest {

    @Mock
    private LoanLimitRepository loanLimitRepository;

    @Mock
    private OrchestratorFeignClient orchestratorFeignClient;

    @InjectMocks
    private SchedulerLimitServiceImpl schedulerLimitService;

    @Test
    @DisplayName("Обработка отсутствия просроченных заявок")
    void testOverdueNotFound() {
        when(loanLimitRepository.findAllByDecisionValidUntilLessThan(
                        any(OffsetDateTime.class), any(OffsetDateTime.class)))
                .thenReturn(List.of());
        schedulerLimitService.checkDecisionValidDate();
        verify(loanLimitRepository, times(1)).findAllByDecisionValidUntilLessThan(any(), any());
        verify(orchestratorFeignClient, times(0)).setRejectedStatuses(any());
    }

    @Test
    @DisplayName("Обработка найденных записей(успешное обновление)")
    void testOverdueFound() {
        List<UUID> list = List.of(UUID.randomUUID(), UUID.randomUUID());
        when(loanLimitRepository.findAllByDecisionValidUntilLessThan(
                        any(OffsetDateTime.class), any(OffsetDateTime.class)))
                .thenReturn(list);
        UpdateStatusesDto updateStatusesDto =
                new UpdateStatusesDto(list, "REJECTED_BY_BANK_INITIATIVE");
        when(orchestratorFeignClient.setRejectedStatuses(updateStatusesDto))
                .thenReturn(ResponseEntity.status(HttpStatus.OK).build());
        schedulerLimitService.checkDecisionValidDate();
        verify(loanLimitRepository, times(1)).findAllByDecisionValidUntilLessThan(any(), any());
        verify(orchestratorFeignClient, times(1)).setRejectedStatuses(updateStatusesDto);
    }
}
