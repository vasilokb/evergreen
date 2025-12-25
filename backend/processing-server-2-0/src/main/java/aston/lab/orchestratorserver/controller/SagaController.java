package aston.lab.orchestratorserver.controller;

import aston.lab.orchestratorserver.api.SagaApi;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import aston.lab.orchestratorserver.handler.SagaHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1.0/orchestrator")
@RequiredArgsConstructor
public class SagaController implements SagaApi {

    private final SagaHandler sagaHandler;

    @Override
    public Mono<PendingSagaResponseDto> startApproval(Mono<LoanRequestIdDto> loanRequestIdDto, ServerWebExchange exchange) {
        return loanRequestIdDto.flatMap(sagaHandler::handleStartApproval);
    }

}
