package aston.lab.orchestratorserver.service.step.impl.limit.updating;

import aston.lab.orchestratorserver.config.ConfigFeignClient;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.dto.CalculateBalanceRequestDto;
import aston.lab.orchestratorserver.data.dto.SubRequestDto;
import aston.lab.orchestratorserver.data.dto.SubRequestResponseDto;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.MessageResponseDto;
import aston.lab.orchestratorserver.integration.loanrequest.service.LoanRequestService;
import aston.lab.orchestratorserver.service.log.ExecutionLogService;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import aston.lab.orchestratorserver.service.step.StepService;
import aston.lab.orchestratorserver.utils.StepUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class CreateSubRequestLoanRequestStepService
        implements StepService<
                SubRequestResponseDto, SubRequestDto, MessageResponseDto, SubRequestDto> {

    private ConfigFeignClient configFeignClient;
    private ExecutionLogService executionLogService;
    private StepNavigationService stepNavigationService;
    private LoanRequestService loanRequestService;

    @Override
    public SubRequestDto getCurrentStepRequest(Saga saga, SagaStep step) {
        return (SubRequestDto)
                executionLogService.getRequestForThisStep(saga, step, SubRequestDto.class);
    }

    @Override
    public boolean supports(SagaStep step) {
        return step.getScenarioType() == ScenarioType.LIMIT_UPDATING
                && step.getStepOrder() == StepUtils.STEP_1;
    }

    @Override
    public SubRequestResponseDto executeStep(Saga saga, SagaStep step) {
        SubRequestDto request = getCurrentStepRequest(saga, step);
        SubRequestResponseDto response = configFeignClient
                .getLoanRequestFeignClient()
                .createSubRequest(step.getActionEndpoint(), request);
        creatNextRequest(saga, request);
        return response;
    }

    public void creatNextRequest(Saga saga, SubRequestDto request) {
        CalculateBalanceRequestDto requestDto =
                new CalculateBalanceRequestDto(request.requestId(), request.takenAmount());
        SagaStep nextStep = stepNavigationService.getNextStep(saga);
        executionLogService.executeLoggingForNextStep(saga, nextStep, requestDto);
    }

    @Override
    public MessageResponseDto compensateExecute(Saga saga, SagaStep step) {
        SubRequestDto request = getCompensationRequest(saga, step);
        return loanRequestService.abortSubRequest(step, request);
    }

    @Override
    public SubRequestDto getCompensationRequest(Saga saga, SagaStep step) {
        return (SubRequestDto)
                executionLogService.getRequestForThisStep(saga, step, SubRequestDto.class);
    }
}
