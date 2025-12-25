package aston.lab.orchestratorserver.service.step;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface StepNavigationService {

    Flux<SagaStep> getStepsForScenario(ScenarioType scenarioType);

    Mono<SagaStep> getCurrentStep(Saga saga);

    Mono<Boolean> isLastStep(Saga saga, SagaStep sagaStep);

}
