package aston.lab.loanrequest.controller;

import aston.lab.loanrequest.api.LoanRequestCompensationApi;
import aston.lab.loanrequest.dto.MessageResponseDto;
import aston.lab.loanrequest.service.LoanRequestCompensationService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/loanrequest-service")
public class LoanRequestCompensationController implements LoanRequestCompensationApi {

    private final LoanRequestCompensationService loanRequestCompensationService;

    @Override
    public ResponseEntity<MessageResponseDto> cancelStatusChangeByOrchestrator(
            @RequestParam("loanRequestId") UUID loanRequestId,
            @RequestParam("status") String status) {
        return ResponseEntity.ok(
                loanRequestCompensationService.cancelStatusByOrchestrator(loanRequestId, status));
    }

    @Override
    public ResponseEntity<MessageResponseDto> cancelSubRequestCreateByOrchestrator(
            @PathVariable("subRequestId") String subRequestId) {
        UUID parsedSubRequestId = UUID.fromString(subRequestId);
        return ResponseEntity.ok(
                loanRequestCompensationService.cancelSubRequestByOrchestrator(parsedSubRequestId));
    }
}
