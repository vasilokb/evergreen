package aston.lab.orchestratorserver.service.step.impl;

import aston.lab.orchestratorserver.client.LimitWebClient;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.dto.ApprovedTermMonthsResponseDto;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.dto.LoanRequestIdDto;
import aston.lab.orchestratorserver.service.step.StepService;
import aston.lab.orchestratorserver.utils.StepUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@AllArgsConstructor
public class CalculateTermStepService implements StepService<ApprovedTermMonthsResponseDto> {

    private final LimitWebClient limitWebClient;

    @Override
    public boolean supports(SagaStep step) {
        return step.stepOrder() == StepUtils.STEP_2 && step.scenarioType() == ScenarioType.LIMIT_APPROVAL;
    }

    @Override
    public Mono<ApprovedTermMonthsResponseDto> executeStep(SagaStep step, LoanRequestIdDto loanRequestIdDto) {
        return limitWebClient.calculateTerm(step.actionEndpoint(), loanRequestIdDto);
    }

}
