package aston.lab.orchestratorserver.integration.loanrequest.service.impl;

import aston.lab.orchestratorserver.config.ConfigFeignClient;
import aston.lab.orchestratorserver.data.dto.SubRequestDto;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.ApprovedStatusResponseDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.LoanRequestInfoDto;
import aston.lab.orchestratorserver.integration.loanrequest.service.LoanRequestService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoanRequestServiceImpl implements LoanRequestService {

    private final ConfigFeignClient feignClient;

    @Override
    public List<LoanRequestInfoDto> enrichLoanRequestsByIds(List<UUID> loanRequestIds) {
        return feignClient.getLoanRequestFeignClient().getLoanRequestInfoByIds(loanRequestIds);
    }

    @Override
    public ApprovedStatusResponseDto updateStatus(SagaStep step, LoanRequestIdDto loanRequestId) {
        return feignClient
                .getLoanRequestFeignClient()
                .updateStatus(step.getActionEndpoint(), loanRequestId);
    }

    @Override
    public MessageResponseDto abortUpdateStatus(
            SagaStep step, LoanRequestIdDto loanRequestId, UUID sagaId) {
        return feignClient
                .getLoanRequestFeignClient()
                .abortUpdateStatus(
                        step.getCompensationEndpoint(),
                        loanRequestId.getLoanRequestId().toString(),
                        sagaId);
    }

    @Override
    public MessageResponseDto abortSubRequest(SagaStep step, SubRequestDto subRequest) {
        return feignClient
                .getLoanRequestFeignClient()
                .cancelSubRequestCreate(
                        step.getCompensationEndpoint(), subRequest.requestId().toString());
    }

    @Override
    public ClientIdDto getClientIdBySubRequestId(SubRequestIdDto subRequestId, UUID requestId) {
        return feignClient
                .getLoanRequestFeignClient()
                .getClientIdBySubRequestId(subRequestId, requestId);
    }
}
