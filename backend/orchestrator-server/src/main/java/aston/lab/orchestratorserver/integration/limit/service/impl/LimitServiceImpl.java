package aston.lab.orchestratorserver.integration.limit.service.impl;

import aston.lab.orchestratorserver.config.ConfigFeignClient;
import aston.lab.orchestratorserver.data.dto.ApprovedAmountResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedRateResponseDto;
import aston.lab.orchestratorserver.data.dto.ApprovedTermMonthsResponseDto;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceRequestDto;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceResponseDto;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.integration.limit.service.LimitService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LimitServiceImpl implements LimitService {

    private final ConfigFeignClient feignClient;

    @Override
    public ApprovedAmountResponseDto calculateLimit(
            SagaStep step, LoanRequestIdDto loanRequestIdDto) {
        return feignClient
                .getLimitFeignClient()
                .calculateLimit(step.getActionEndpoint(), loanRequestIdDto);
    }

    @Override
    public MessageResponseDto deleteApprovedAmount(SagaStep step, LoanRequestIdDto loanRequestId) {
        return feignClient
                .getLimitFeignClient()
                .deleteApprovedAmount(
                        step.getCompensationEndpoint(),
                        loanRequestId.getLoanRequestId().toString());
    }

    @Override
    public ApprovedTermMonthsResponseDto calculateTerm(
            SagaStep step, LoanRequestIdDto loanRequestId, UUID sagaId) {
        return feignClient
                .getLimitFeignClient()
                .calculateTerm(step.getActionEndpoint(), loanRequestId, sagaId);
    }

    @Override
    public MessageResponseDto deleteTermMonths(SagaStep step, LoanRequestIdDto loanRequestId) {
        return feignClient
                .getLimitFeignClient()
                .deleteTermMonths(
                        step.getCompensationEndpoint(),
                        loanRequestId.getLoanRequestId().toString());
    }

    @Override
    public ApprovedRateResponseDto calculateRate(
            UUID sagaId, SagaStep step, LoanRequestIdDto loanRequestId) {
        return feignClient
                .getLimitFeignClient()
                .calculateRate(sagaId, step.getActionEndpoint(), loanRequestId);
    }

    @Override
    public MessageResponseDto deleteLimitRate(SagaStep step, LoanRequestIdDto loanRequestId) {
        return feignClient
                .getLimitFeignClient()
                .deleteLimitRate(
                        step.getCompensationEndpoint(),
                        loanRequestId.getLoanRequestId().toString());
    }

    @Override
    public CalculateBalanceResponseDto calculateBalance(
            SagaStep step, CalculateBalanceRequestDto calculateBalanceRequestDto) {
        return feignClient
                .getLimitFeignClient()
                .calculateBalance(step.getActionEndpoint(), calculateBalanceRequestDto);
    }

    @Override
    public MessageResponseDto rollbackBalance(
            SagaStep step, CalculateBalanceRequestDto calculateBalanceRequestDto) {
        return feignClient
                .getLimitFeignClient()
                .rollbackBalance(step.getActionEndpoint(), calculateBalanceRequestDto);
    }
}
