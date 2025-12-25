package aston.lab.orchestratorserver.service.orchestrator;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import reactor.core.publisher.Mono;

public interface SagaStateService {

    Mono<Saga> updateSagaSuccess(Saga saga, SagaStep step);

    Mono<Void> updateSagaFailed(Saga saga, SagaStep step, Exception e);

    Mono<Saga> completeSaga(Saga saga);

}
