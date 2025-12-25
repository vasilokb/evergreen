package aston.lab.orchestratorserver.service.step;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;

public interface StepExecutor {

    void execute(Saga saga, SagaStep step);

    void compensationExecute(Saga sage, SagaStep sagaStep);
}
