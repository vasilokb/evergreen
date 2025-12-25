package aston.lab.limitserver.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.dto.DecisionStatus;
import aston.lab.limitserver.dto.feign.UpdateStatusRequestDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import aston.lab.limitserver.service.impl.StatusServiceImpl;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapper;
import feign.FeignException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class StatusServiceTest {

    @Mock
    private LoanLimitDtoMapper loanLimitDtoMapper;

    @Mock
    private OrchestratorFeignClient orchestratorFeignClient;

    @InjectMocks
    private StatusServiceImpl statusService;

    @Test
    void updateStatus_ShouldCallFeignClientWithMappedDto() {
        LoanLimit loanLimit = new LoanLimit();
        UpdateStatusRequestDto expectedDto =
                new UpdateStatusRequestDto(DecisionStatus.APPROVED.getValue(), UUID.randomUUID());

        when(loanLimitDtoMapper.toUpdateStatusRequestDto(loanLimit)).thenReturn(expectedDto);

        statusService.updateStatus(loanLimit);

        verify(loanLimitDtoMapper).toUpdateStatusRequestDto(loanLimit);
        verify(orchestratorFeignClient).updateStatus(expectedDto);
    }

    @Test
    void updateStatus_ShouldThrowException_WhenFeignClientFails() {
        LoanLimit loanLimit = new LoanLimit();
        UpdateStatusRequestDto expectedDto =
                new UpdateStatusRequestDto(DecisionStatus.APPROVED.getValue(), UUID.randomUUID());

        when(loanLimitDtoMapper.toUpdateStatusRequestDto(loanLimit)).thenReturn(expectedDto);
        doThrow(FeignException.class).when(orchestratorFeignClient).updateStatus(expectedDto);

        assertThrows(FeignException.class, () -> statusService.updateStatus(loanLimit));
    }
}
