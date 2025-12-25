package aston.lab.limitserver.service.impl;

import aston.lab.limitserver.data.model.LoanLimit;
import aston.lab.limitserver.dto.feign.UpdateStatusRequestDto;
import aston.lab.limitserver.integration.orchestrator.feign.OrchestratorFeignClient;
import aston.lab.limitserver.service.StatusService;
import aston.lab.limitserver.service.mapper.LoanLimitDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StatusServiceImpl implements StatusService {

    private final LoanLimitDtoMapper loanLimitDtoMapper;
    private final OrchestratorFeignClient orchestratorFeignClient;

    @Override
    public void updateStatus(LoanLimit loanLimit) {
        UpdateStatusRequestDto updateStatusRequestDto =
                loanLimitDtoMapper.toUpdateStatusRequestDto(loanLimit);
        orchestratorFeignClient.updateStatus(updateStatusRequestDto);
    }
}
