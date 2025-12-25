package aston.lab.orchestratorserver.data.repository;

import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.SagaStep;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SagaStepRepository extends JpaRepository<SagaStep, UUID> {

    List<SagaStep> findByScenarioTypeOrderByStepOrderAsc(ScenarioType scenarioType);
}
