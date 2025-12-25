package aston.lab.orchestratorserver.data.repository;

import aston.lab.orchestratorserver.data.model.ExecutionLog;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import java.util.UUID;

public interface ExecutionLogRepository extends ReactiveCrudRepository<ExecutionLog, UUID> {

}
