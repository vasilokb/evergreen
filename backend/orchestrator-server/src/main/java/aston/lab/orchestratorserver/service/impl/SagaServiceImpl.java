package aston.lab.orchestratorserver.service.impl;

import aston.lab.orchestratorserver.dto.LimitUpdateRequestDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import aston.lab.orchestratorserver.service.SagaService;
import aston.lab.orchestratorserver.service.orchestrator.OrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SagaServiceImpl implements SagaService {

    private final @Qualifier("limitApprovalOrchestratorService") OrchestratorService
            limitApprovalOrchestratorService;

    private final @Qualifier("limitUpdatingOrchestratorService") OrchestratorService
            limitUpdatingOrchestratorService;

    @Override
    public PendingSagaResponseDto startLimitApproval(LoanRequestIdDto loanRequestIdDto) {
        return limitApprovalOrchestratorService.execute(loanRequestIdDto);
    }

    @Override
    public PendingSagaResponseDto startLimitUpdating(LimitUpdateRequestDto limitUpdateRequestDto) {
        return limitUpdatingOrchestratorService.execute(limitUpdateRequestDto);
    }
}
