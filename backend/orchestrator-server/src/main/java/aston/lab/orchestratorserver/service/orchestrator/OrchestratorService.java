package aston.lab.orchestratorserver.service.orchestrator;

import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;

public interface OrchestratorService<T> {

    PendingSagaResponseDto execute(T requestDto);
}
