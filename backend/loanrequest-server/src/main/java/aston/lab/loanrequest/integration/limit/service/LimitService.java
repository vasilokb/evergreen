package aston.lab.loanrequest.integration.limit.service;

import aston.lab.loanrequest.integration.limit.dto.request.LimitRequestLoanRequestIds;
import aston.lab.loanrequest.integration.limit.dto.response.LimitAutofillResponseDto;
import aston.lab.loanrequest.integration.limit.dto.response.LimitFilteredResponseDto;
import java.util.List;
import java.util.UUID;

public interface LimitService {

    List<LimitFilteredResponseDto> getLimit(LimitRequestLoanRequestIds loanRequestId);

    LimitAutofillResponseDto getLimitById(UUID requestId);
}
