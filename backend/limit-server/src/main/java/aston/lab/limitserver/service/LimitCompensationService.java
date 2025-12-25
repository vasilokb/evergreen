package aston.lab.limitserver.service;

import aston.lab.limitserver.dto.DeletedTermMonthsResponseDto;
import aston.lab.limitserver.dto.LoanLimitUpdateRemainingAmountRequestDto;
import aston.lab.limitserver.dto.MessageResponseDto;
import aston.lab.limitserver.dto.RateCancellationResponseDto;
import java.util.UUID;

public interface LimitCompensationService {

    MessageResponseDto deleteLimitApprovedAmount(UUID loanRequestId);

    DeletedTermMonthsResponseDto deleteLimitTermMonths(UUID loanRequestId);

    RateCancellationResponseDto cancelCalculateRate(UUID loanRequestId);

    MessageResponseDto returnCalcBalance(LoanLimitUpdateRemainingAmountRequestDto requestDto);
}
