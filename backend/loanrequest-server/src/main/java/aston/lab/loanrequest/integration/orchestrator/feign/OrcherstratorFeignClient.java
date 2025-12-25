package aston.lab.loanrequest.integration.orchestrator.feign;

import aston.lab.loanrequest.integration.orchestrator.dto.ClientIdDto;
import aston.lab.loanrequest.integration.orchestrator.dto.ClientIdentityInfoDto;
import aston.lab.loanrequest.integration.orchestrator.dto.LoanRequestApprovalRequestDto;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "orchestrator-server")
public interface OrcherstratorFeignClient {

    @PostMapping("/api/v1.0/orchestrator/start-approval")
    void sendLoanRequestForApproval(
            @RequestBody LoanRequestApprovalRequestDto loanRequestApprovalRequestDto);

    @GetMapping("/api/v1.0/orchestrator/channel_notification")
    ResponseEntity<List<ClientIdentityInfoDto>> getClientIdentityInfo(
            @RequestBody List<ClientIdDto> clientIdDtoList);
}
