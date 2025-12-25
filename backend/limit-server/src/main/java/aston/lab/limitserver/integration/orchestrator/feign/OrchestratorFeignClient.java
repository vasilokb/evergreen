package aston.lab.limitserver.integration.orchestrator.feign;

import aston.lab.limitserver.dto.MessageResponseDto;
import aston.lab.limitserver.dto.feign.UpdateStatusRequestDto;
import aston.lab.limitserver.dto.feign.UpdateStatusesDto;
import aston.lab.limitserver.integration.orchestrator.dto.request.LimitExpirationNotificationDto;
import aston.lab.limitserver.integration.orchestrator.dto.response.EnrichLoanRequestResponseDto;
import aston.lab.limitserver.integration.orchestrator.dto.response.LimitWithClientInfoResponseDto;
import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "orchestrator-server")
public interface OrchestratorFeignClient {

    @PostMapping("/api/v1.0/orchestrator/update-status")
    MessageResponseDto updateStatus(@RequestBody UpdateStatusRequestDto updateStatusRequestDto);

    @PatchMapping("/api/v1.0/orchestrator/change-statuses")
    ResponseEntity<Void> setRejectedStatuses(@RequestBody UpdateStatusesDto updateStatusesDto);

    @PostMapping("/api/v1.0/orchestrator/client-info")
    List<LimitWithClientInfoResponseDto> getClientInfo(
            @RequestBody List<LimitExpirationNotificationDto> expirationNotificationDto);

    @PostMapping("/api/v1.0/orchestrator/enrich-loanrequest")
    List<EnrichLoanRequestResponseDto> enrichLoanRequest(@RequestBody List<UUID> requestIds);
}
