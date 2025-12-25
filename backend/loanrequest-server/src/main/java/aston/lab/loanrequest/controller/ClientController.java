package aston.lab.loanrequest.controller;

import aston.lab.loanrequest.api.ClientApi;
import aston.lab.loanrequest.configuration.constant.HeaderName;
import aston.lab.loanrequest.dto.ClientIdDto;
import aston.lab.loanrequest.dto.ClientLimitResponseDto;
import aston.lab.loanrequest.dto.ClientResponseDto;
import aston.lab.loanrequest.dto.SubRequestIdDto;
import aston.lab.loanrequest.service.LoanRequestService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/loanrequest-service")
public class ClientController implements ClientApi {

    private final LoanRequestService loanRequestService;

    @Override
    public ResponseEntity<ClientResponseDto> getClient(
            @RequestParam(value = "clientId") UUID clientId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(loanRequestService.getClientById(clientId));
    }

    @Override
    public ResponseEntity<ClientLimitResponseDto> getClientWithLimit(UUID requestId) {
        return ResponseEntity.ok(loanRequestService.getClientAndLimitById(requestId));
    }

    @Override
    public ResponseEntity<ClientIdDto> getClientIdBySubRequestId(
            UUID xRequestID, SubRequestIdDto subRequestIdDto) {
        return ResponseEntity.ok()
                .header(HeaderName.X_REQUEST_ID, xRequestID.toString())
                .body(loanRequestService.getClientIdBySubRequestId(subRequestIdDto));
    }
}
