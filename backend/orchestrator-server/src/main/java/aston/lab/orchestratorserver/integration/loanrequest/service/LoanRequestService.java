package aston.lab.orchestratorserver.integration.loanrequest.service;

import aston.lab.orchestratorserver.data.dto.SubRequestDto;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.ApprovedStatusResponseDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.LoanRequestInfoDto;
import java.util.List;
import java.util.UUID;

public interface LoanRequestService {

    List<LoanRequestInfoDto> enrichLoanRequestsByIds(List<UUID> loanRequestIds);

    ApprovedStatusResponseDto updateStatus(SagaStep step, LoanRequestIdDto loanRequestId);

    MessageResponseDto abortUpdateStatus(
            SagaStep step, LoanRequestIdDto loanRequestId, UUID sagaId);

    MessageResponseDto abortSubRequest(SagaStep step, SubRequestDto subRequest);

    ClientIdDto getClientIdBySubRequestId(SubRequestIdDto subRequestId, UUID requestId);
}
