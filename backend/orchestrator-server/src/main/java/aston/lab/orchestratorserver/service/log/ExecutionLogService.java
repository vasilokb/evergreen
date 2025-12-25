package aston.lab.orchestratorserver.service.log;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;

public interface ExecutionLogService {

    void executeLoggingStartedStep(Saga saga, SagaStep sagaStep);

    void executeLoggingCompensatedStep(Saga saga, SagaStep sagaStep, Object response);

    void executeLoggingSuccessStep(Saga saga, SagaStep sagaStep, Object response);

    void executeLoggingFailed(Saga saga, SagaStep sagaStep, Exception e);

    void executeLoggingForNextStep(Saga saga, SagaStep nextSagaStep, Object nextStepRequest);

    Object getRequestForThisStep(Saga saga, SagaStep sagaStep, Class<?> dtoClass);
}
