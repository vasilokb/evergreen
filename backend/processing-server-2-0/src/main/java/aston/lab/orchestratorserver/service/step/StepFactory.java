package aston.lab.orchestratorserver.service.step;

import aston.lab.orchestratorserver.data.model.SagaStep;
import reactor.core.publisher.Mono;

public interface StepFactory {

    Mono<StepService<?>> getStepService(SagaStep sagaStep);

}
