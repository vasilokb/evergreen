package aston.lab.limitserver.service;

import aston.lab.limitserver.dto.ApprovedAmountResponseDto;
import aston.lab.limitserver.dto.ApprovedRateResponseDto;
import aston.lab.limitserver.dto.ApprovedTermMonthsResponseDto;
import aston.lab.limitserver.dto.LoanLimitRemainingAmountResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import java.util.UUID;

public interface CalculateLimitService {

    ApprovedAmountResponseDto calculateLimit(UUID loanRequestId);

    ApprovedTermMonthsResponseDto calculateTermMonth(UUID loanRequestId);

    ApprovedRateResponseDto calculateRate(UUID loanRequestId);

    LoanLimitRemainingAmountResponseDto calculateAmountSubRequest(
            LoanLimitUpdateRemainingAmountRequestDto loanLimitForUpdateRemainingAmountRequestDto);
}
