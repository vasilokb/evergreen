package aston.lab.orchestratorserver.integration.limit.service;

import aston.lab.orchestratorserver.data.dto.ApprovedAmountResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedRateResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedTermMonthsResponseDto;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceRequestDto;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceResponseDto;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import java.util.UUID;

public interface LimitService {

    ApprovedAmountResponseDto calculateLimit(SagaStep step, LoanRequestIdDto loanRequestId);

    MessageResponseDto deleteApprovedAmount(SagaStep step, LoanRequestIdDto loanRequestId);

    ApprovedTermMonthsResponseDto calculateTerm(
            SagaStep step, LoanRequestIdDto loanRequestId, UUID sagaId);

    MessageResponseDto deleteTermMonths(SagaStep step, LoanRequestIdDto loanRequestId);

    ApprovedRateResponseDto calculateRate(
            UUID sagaId, SagaStep step, LoanRequestIdDto loanRequestId);

    MessageResponseDto deleteLimitRate(SagaStep step, LoanRequestIdDto loanRequestId);

    CalculateBalanceResponseDto calculateBalance(
            SagaStep step, CalculateBalanceRequestDto calculateBalanceRequestDto);

    MessageResponseDto rollbackBalance(
            SagaStep step, CalculateBalanceRequestDto calculateBalanceRequestDto);
}
