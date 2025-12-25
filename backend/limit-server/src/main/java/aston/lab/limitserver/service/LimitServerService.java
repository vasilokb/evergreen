package aston.lab.limitserver.service;

import aston.lab.limitserver.dto.DecisionStatusRequestDto;
import aston.lab.limitserver.dto.DecisionStatusResponseDto;
import aston.lab.limitserver.dto.EnrichStatusRequestDto;
import aston.lab.limitserver.dto.LimitInfoResponseDto;
import aston.lab.limitserver.dto.LimitSpecificInfoResponseDto;
import aston.lab.limitserver.dto.LoanRequestApprovedStatusResponseDto;
import aston.lab.limitserver.dto.LoanRequestIdsDto;
import java.util.List;
import java.util.UUID;

public interface LimitServerService {

    DecisionStatusResponseDto changeStatus(DecisionStatusRequestDto decisionStatusRequestDto);

    List<LimitInfoResponseDto> getLimitInfoByLoanRequestId(LoanRequestIdsDto loanRequestsId);

    LoanRequestApprovedStatusResponseDto enrichStatus(
            EnrichStatusRequestDto enrichStatusRequestDto);

    LimitSpecificInfoResponseDto getLimitInfo(UUID limitId);
}
