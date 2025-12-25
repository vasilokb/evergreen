package aston.lab.loanrequest.integration.orchestrator.service;

import aston.lab.loanrequest.integration.orchestrator.dto.ClientIdDto;
import aston.lab.loanrequest.integration.orchestrator.dto.ClientIdentityInfoDto;
import aston.lab.loanrequest.integration.orchestrator.dto.LoanRequestApprovalRequestDto;
import java.util.List;

public interface OrchestratorService {

    void startLoanRequestApproval(LoanRequestApprovalRequestDto loanRequestApprovalRequestDto);

    List<ClientIdentityInfoDto> getClientIdentityInfo(List<ClientIdDto> clientIdDtoList);
}
