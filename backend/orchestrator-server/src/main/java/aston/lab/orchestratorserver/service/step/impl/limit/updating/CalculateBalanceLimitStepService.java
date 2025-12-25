package aston.lab.orchestratorserver.service.step.impl.limit.updating;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceRequestDto;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceResponseDto;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.integration.limit.service.LimitService;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import aston.lab.orchestratorserver.service.step.StepService;
import aston.lab.orchestratorserver.utils.StepUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class CalculateBalanceLimitStepService
        implements StepService<
                CalculateBalanceResponseDto,
                CalculateBalanceRequestDto,
                MessageResponseDto,
                CalculateBalanceRequestDto> {

    private final LimitService limitService;
    private final ExecutionLogService executionLogService;

    @Override
    public CalculateBalanceRequestDto getCurrentStepRequest(Saga saga, SagaStep step) {
        return (CalculateBalanceRequestDto) executionLogService.getRequestForThisStep(
                saga, step, CalculateBalanceRequestDto.class);
    }

    @Override
    public boolean supports(SagaStep step) {
        return step.getScenarioType() == ScenarioType.LIMIT_UPDATING
                && step.getStepOrder() == StepUtils.STEP_2;
    }

    @Override
    public CalculateBalanceResponseDto executeStep(Saga saga, SagaStep step) {
        CalculateBalanceRequestDto calcRequestDto = getCurrentStepRequest(saga, step);
        return limitService.calculateBalance(step, calcRequestDto);
    }

    @Override
    public MessageResponseDto compensateExecute(Saga saga, SagaStep step) {
        return limitService.rollbackBalance(step, getCompensationRequest(saga, step));
    }

    @Override
    public CalculateBalanceRequestDto getCompensationRequest(Saga saga, SagaStep step) {
        return getCurrentStepRequest(saga, step);
    }
}
