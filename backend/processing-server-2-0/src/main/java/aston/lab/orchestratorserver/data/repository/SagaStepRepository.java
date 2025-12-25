package aston.lab.orchestratorserver.data.repository;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.SagaStep;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import java.util.UUID;

public interface SagaStepRepository extends ReactiveCrudRepository<SagaStep, UUID> {

    Flux<SagaStep> findByScenarioTypeOrderByStepOrderAsc(ScenarioType scenarioType);

}
