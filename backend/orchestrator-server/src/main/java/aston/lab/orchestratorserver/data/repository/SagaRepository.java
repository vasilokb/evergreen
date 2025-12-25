package aston.lab.orchestratorserver.data.repository;

import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.constant.ScenarioType;
import aston.lab.orchestratorserver.data.model.Saga;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SagaRepository extends JpaRepository<Saga, UUID> {

    List<Saga> findByScenarioTypeAndStatusIn(
            ScenarioType scenarioType, Collection<SagaStatus> statuses);
}
