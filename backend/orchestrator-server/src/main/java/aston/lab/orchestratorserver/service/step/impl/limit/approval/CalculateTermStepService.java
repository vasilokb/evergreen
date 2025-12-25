package aston.lab.orchestratorserver.service.step.impl.limit.approval;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.dto.ApprovedTermMonthsResponseDto;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.integration.limit.service.LimitService;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import aston.lab.orchestratorserver.service.step.StepService;
import aston.lab.orchestratorserver.utils.StepUtils;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class CalculateTermStepService
        implements StepService<
                ApprovedTermMonthsResponseDto,
                LoanRequestIdDto,
                MessageResponseDto,
                LoanRequestIdDto> {

    private final ExecutionLogService executionLogService;
    private final StepNavigationService stepNavigationService;
    private final LimitService limitService;

    @Override
    public LoanRequestIdDto getCurrentStepRequest(Saga saga, SagaStep step) {
        return (LoanRequestIdDto)
                executionLogService.getRequestForThisStep(saga, step, LoanRequestIdDto.class);
    }

    @Override
    public boolean supports(SagaStep step) {
        return step.getScenarioType() == ScenarioType.LIMIT_APPROVAL
                && step.getStepOrder() == StepUtils.STEP_2;
    }

    @Override
    public ApprovedTermMonthsResponseDto executeStep(Saga saga, SagaStep step) {
        LoanRequestIdDto request = getCurrentStepRequest(saga, step);
        ApprovedTermMonthsResponseDto approvedTermMonthsResponseDto =
                limitService.calculateTerm(step, request, saga.getId());
        createNextRequest(saga, request);
        log.debug(
                "Успешное выполнение шага {}, сценарий {}",
                step.getStepOrder(),
                saga.getScenarioType());
        return approvedTermMonthsResponseDto;
    }

    public void createNextRequest(Saga saga, LoanRequestIdDto request) {
        SagaStep nextStep = stepNavigationService.getNextStep(saga);
        executionLogService.executeLoggingForNextStep(saga, nextStep, request);
    }

    @Override
    public MessageResponseDto compensateExecute(Saga saga, SagaStep step) {
        log.debug(
                "Успешное выполнение компенсации: шаг {}, сценарий {}",
                step.getStepOrder(),
                saga.getScenarioType());
        return limitService.deleteTermMonths(step, getCompensationRequest(saga, step));
    }

    @Override
    public LoanRequestIdDto getCompensationRequest(Saga saga, SagaStep step) {
        return new LoanRequestIdDto(UUID.fromString(saga.getLoanRequestId()));
    }
}
