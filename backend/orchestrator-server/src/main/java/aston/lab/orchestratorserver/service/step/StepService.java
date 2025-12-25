package aston.lab.orchestratorserver.service.step;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;

public interface StepService<R, T, U, V> {

    boolean supports(SagaStep step);

    R executeStep(Saga saga, SagaStep step);

    T getCurrentStepRequest(Saga saga, SagaStep step);

    U compensateExecute(Saga saga, SagaStep step);

    V getCompensationRequest(Saga saga, SagaStep step);
}
