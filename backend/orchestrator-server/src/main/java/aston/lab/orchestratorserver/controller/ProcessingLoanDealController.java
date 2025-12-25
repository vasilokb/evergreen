package aston.lab.orchestratorserver.controller;

import aston.lab.orchestratorserver.api.LoanDealProcessingApi;
import aston.lab.orchestratorserver.config.constant.HeaderName;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import aston.lab.orchestratorserver.service.ProcessingLoanDealService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/orchestrator")
public class ProcessingLoanDealController implements LoanDealProcessingApi {

    private final ProcessingLoanDealService processingLoanDealService;

    @Override
    public ResponseEntity<ChannelNotificationDto> getNotificationChannelBySubRequestId(
            UUID xRequestID, SubRequestIdDto subRequestIdDto) {
        return ResponseEntity.ok()
                .header(HeaderName.X_REQUEST_ID, xRequestID.toString())
                .body(processingLoanDealService.getChannelNotification(
                        xRequestID, subRequestIdDto));
    }
}
