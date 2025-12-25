package aston.lab.loanrequest.integration.orchestrator.service.impl;

import aston.lab.loanrequest.integration.orchestrator.dto.ClientIdDto;
import aston.lab.loanrequest.integration.orchestrator.dto.ClientIdentityInfoDto;
import aston.lab.loanrequest.integration.orchestrator.dto.LoanRequestApprovalRequestDto;
import aston.lab.loanrequest.integration.orchestrator.feign.OrcherstratorFeignClient;
import aston.lab.loanrequest.integration.orchestrator.service.OrchestratorService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrchestratorServiceImpl implements OrchestratorService {

    private final OrcherstratorFeignClient orcherstratorFeignClient;

    @Override
    @Async
    public void startLoanRequestApproval(
            LoanRequestApprovalRequestDto loanRequestApprovalRequestDto) {
        orcherstratorFeignClient.sendLoanRequestForApproval(loanRequestApprovalRequestDto);
    }

    @Override
    public List<ClientIdentityInfoDto> getClientIdentityInfo(List<ClientIdDto> clientIdDtoList) {
        return orcherstratorFeignClient.getClientIdentityInfo(clientIdDtoList).getBody();
    }
}
