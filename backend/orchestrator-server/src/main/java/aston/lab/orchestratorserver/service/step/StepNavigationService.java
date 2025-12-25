package aston.lab.orchestratorserver.service.step;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import java.util.List;

public interface StepNavigationService {

    List<SagaStep> getStepsForScenario(ScenarioType scenarioType);

    SagaStep getCurrentStep(Saga saga);

    SagaStep getNextStep(Saga saga);

    boolean isLastStep(Saga saga, SagaStep sagaStep);

    boolean hasMoreSteps(Saga saga, SagaStep sagaStep);
}
