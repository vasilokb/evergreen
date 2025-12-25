package aston.lab.orchestratorserver.service.step.impl;

import aston.lab.orchestratorserver.client.LoanRequestWebClient;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.dto.ApprovedAmountResponseDto;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.service.step.StepService;
import aston.lab.orchestratorserver.utils.StepUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class UpdateLoanStatusStepService implements StepService<ApprovedAmountResponseDto> {

    private final LoanRequestWebClient loanRequestWebClient;

    @Override
    public boolean supports(SagaStep step) {
        return step.stepOrder() == StepUtils.STEP_4 && step.scenarioType() == ScenarioType.LIMIT_APPROVAL;
    }

    @Override
    public Mono<ApprovedAmountResponseDto> executeStep(SagaStep step, LoanRequestIdDto loanRequestIdDto) {
        return loanRequestWebClient.updateStatus(step.actionEndpoint(), loanRequestIdDto);
    }

}
