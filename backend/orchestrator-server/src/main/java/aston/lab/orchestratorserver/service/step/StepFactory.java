package aston.lab.orchestratorserver.service.step;

import aston.lab.orchestratorserver.data.model.SagaStep;

public interface StepFactory {

    StepService getStepService(SagaStep sagaStep);
}
