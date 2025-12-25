package aston.lab.orchestratorserver.service.step.impl;

import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.data.repository.SagaStepRepository;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class StepNavigationServiceImpl implements StepNavigationService {

    private final SagaStepRepository sagaStepRepository;

    @Override
    public Flux<SagaStep> getStepsForScenario(ScenarioType scenarioType) {
        return sagaStepRepository.findByScenarioTypeOrderByStepOrderAsc(scenarioType);
    }

    @Override
    public Mono<SagaStep> getCurrentStep(Saga saga) {
        if (saga.status().equals(SagaStatus.COMPLETED) || saga.status().equals(SagaStatus.FAILED)) {
            return Mono.empty();
        }

        return getStepsForScenario(saga.scenarioType())
                .filter(step -> step.stepOrder() == saga.currentStep())
                .singleOrEmpty();
    }

    @Override
    public Mono<Boolean> isLastStep(Saga saga, SagaStep sagaStep) {
        return getStepsForScenario(saga.scenarioType())
                .collectList()
                .map(steps -> {
                    if (steps.isEmpty()) {
                        return true;
                    }
                    SagaStep lastStep = steps.get(steps.size() - 1);
                    return lastStep.stepOrder() == sagaStep.stepOrder();
                });
    }

}
