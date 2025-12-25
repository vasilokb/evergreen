package aston.lab.orchestratorserver.service.step.impl;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import aston.lab.orchestratorserver.data.repository.SagaStepRepository;
import aston.lab.orchestratorserver.service.step.StepNavigationService;
import aston.lab.orchestratorserver.utils.StepUtils;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StepNavigationServiceImpl implements StepNavigationService {

    private final SagaStepRepository sagaStepRepository;

    @Override
    public List<SagaStep> getStepsForScenario(ScenarioType scenarioType) {
        return sagaStepRepository.findByScenarioTypeOrderByStepOrderAsc(scenarioType);
    }

    @Override
    public SagaStep getCurrentStep(Saga saga) {
        List<SagaStep> steps = getStepsForScenario(saga.getScenarioType());
        return steps.stream()
                .filter(step -> step.getStepOrder() == saga.getCurrentStep())
                .findFirst()
                .orElse(null);
    }

    @Override
    public SagaStep getNextStep(Saga saga) {
        List<SagaStep> steps = getStepsForScenario(saga.getScenarioType());
        return steps.stream()
                .filter(step -> step.getStepOrder() == (saga.getCurrentStep() + 1))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean isLastStep(Saga saga, SagaStep sagaStep) {
        List<SagaStep> steps = getStepsForScenario(saga.getScenarioType());
        return steps.isEmpty()
                || sagaStep.getStepOrder() == steps.get(steps.size() - 1).getStepOrder();
    }

    @Override
    public boolean hasMoreSteps(Saga saga, SagaStep sagaStep) {
        List<SagaStep> steps = getStepsForScenario(saga.getScenarioType());
        return steps.isEmpty() || sagaStep.getStepOrder() - 1 == StepUtils.STEP_0;
    }
}
