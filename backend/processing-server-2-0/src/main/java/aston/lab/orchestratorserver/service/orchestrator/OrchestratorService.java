package aston.lab.orchestratorserver.service.orchestrator;

import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import reactor.core.publisher.Mono;

public interface OrchestratorService {

    Mono<PendingSagaResponseDto> execute(LoanRequestIdDto loanRequestIdDto);

}
