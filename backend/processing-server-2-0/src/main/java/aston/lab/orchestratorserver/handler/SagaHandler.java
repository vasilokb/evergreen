package aston.lab.orchestratorserver.handler;

import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import aston.lab.orchestratorserver.service.orchestrator.OrchestratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class SagaHandler {

    private final OrchestratorService orchestratorService;

    public Mono<PendingSagaResponseDto> handleStartApproval(LoanRequestIdDto dto) {
        return orchestratorService.execute(dto);
    }

}
