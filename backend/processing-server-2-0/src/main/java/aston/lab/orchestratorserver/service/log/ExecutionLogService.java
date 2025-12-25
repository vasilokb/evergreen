package aston.lab.orchestratorserver.service.log;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import reactor.core.publisher.Mono;

public interface ExecutionLogService {

    Mono<Void> executeLoggingStartedStep(Saga saga, SagaStep sagaStep, Object request);

    Mono<Void> executeLoggingCompensatedStep(Saga saga, SagaStep sagaStep, Object response);

    Mono<Void> executeLoggingSuccessStep(Saga saga, SagaStep sagaStep, Object response);

    Mono<Void> executeLoggingFailed(Saga saga, SagaStep sagaStep, Exception e);

}
