package aston.lab.orchestratorserver.controller;

import aston.lab.orchestratorserver.api.SagaApi;
import aston.lab.orchestratorserver.dto.LimitUpdateRequestDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import aston.lab.orchestratorserver.service.SagaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1.0/orchestrator")
@RequiredArgsConstructor
public class SagaController implements SagaApi {

    private final SagaService sagaService;

    @Override
    public ResponseEntity<PendingSagaResponseDto> startApproval(LoanRequestIdDto loanRequestIdDto) {
        return ResponseEntity.ok(sagaService.startLimitApproval(loanRequestIdDto));
    }

    @Override
    public ResponseEntity<PendingSagaResponseDto> startUpdating(
            LimitUpdateRequestDto limitUpdateRequestDto) {
        return ResponseEntity.ok(sagaService.startLimitUpdating(limitUpdateRequestDto));
    }
}
