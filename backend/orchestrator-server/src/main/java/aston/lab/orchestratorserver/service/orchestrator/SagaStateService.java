package aston.lab.orchestratorserver.service.orchestrator;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;

public interface SagaStateService {

    Saga updateSagaSuccess(Saga saga, SagaStep step);

    Saga compensateSagaSuccess(Saga saga, SagaStep step);

    Saga completeSaga(Saga saga);

    void updateSagaToRollback(Saga saga, SagaStep sagaStep);

    Saga updateSagaToFailed(Saga saga);
}
