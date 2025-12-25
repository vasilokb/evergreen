package aston.lab.orchestratorserver.service;

import aston.lab.orchestratorserver.dto.LimitUpdateRequestDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;

public interface SagaService {

    PendingSagaResponseDto startLimitApproval(LoanRequestIdDto loanRequestIdDto);

    PendingSagaResponseDto startLimitUpdating(LimitUpdateRequestDto limitUpdateRequestDto);
}
