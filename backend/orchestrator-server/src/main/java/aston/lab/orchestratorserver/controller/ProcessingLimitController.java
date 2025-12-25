package aston.lab.orchestratorserver.controller;

import aston.lab.orchestratorserver.api.LimitProcessingApi;
import aston.lab.orchestratorserver.dto.ClientEmailResponseDto;
import aston.lab.orchestratorserver.dto.LimitExpirationNotificationRequestDto;
import aston.lab.orchestratorserver.dto.LimitWithClientInfoResponseDto;
import aston.lab.orchestratorserver.service.ProcessingLimitService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1.0/orchestrator")
@RequiredArgsConstructor
public class ProcessingLimitController implements LimitProcessingApi {

    private final ProcessingLimitService processingLimitService;

    @Override
    public ResponseEntity<List<LimitWithClientInfoResponseDto>> aggregateLimitsWithClientInfo(
            UUID xRequestId,
            List<LimitExpirationNotificationRequestDto> limitExpirationNotificationRequestDto) {

        List<LimitWithClientInfoResponseDto> resultData =
                processingLimitService.aggregateClientData(
                        xRequestId, limitExpirationNotificationRequestDto);

        return ResponseEntity.ok().header("X-Request-ID", xRequestId.toString()).body(resultData);
    }

    @Override
    public ResponseEntity<List<ClientEmailResponseDto>> getClientEmail(
            @RequestHeader("X-Request-ID") UUID xRequestId,
            @RequestBody List<UUID> loanRequestIds) {

        List<ClientEmailResponseDto> result =
                processingLimitService.getClientEmailData(xRequestId, loanRequestIds);

        return ResponseEntity.ok().header("X-Request-ID", xRequestId.toString()).body(result);
    }
}
