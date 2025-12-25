package aston.lab.orchestratorserver.service.step;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import reactor.core.publisher.Mono;

public interface StepExecutor {

    Mono<Void> execute(Saga saga, SagaStep step);

}
