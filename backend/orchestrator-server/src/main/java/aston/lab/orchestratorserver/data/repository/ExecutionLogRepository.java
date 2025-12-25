package aston.lab.orchestratorserver.data.repository;

import aston.lab.orchestratorserver.data.constant.ExecutionStatus;
import aston.lab.orchestratorserver.data.model.ExecutionLog;
import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.data.model.SagaStep;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, UUID> {

    @Query(
            "SELECT e FROM ExecutionLog e WHERE e.saga = :saga AND e.sagaStep = :sagaStep AND e.status = :status ORDER BY e.id DESC LIMIT 1")
    ExecutionLog findFirstBySagaAndSagaStepAndStatus(
            @Param("saga") Saga saga,
            @Param("sagaStep") SagaStep sagaStep,
            @Param("status") ExecutionStatus status);
}
