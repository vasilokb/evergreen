package aston.lab.orchestratorserver.data.repository;

import aston.lab.orchestratorserver.data.constant.SagaStatus;
import aston.lab.orchestratorserver.data.model.Saga;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import java.util.Collection;
import java.util.UUID;

public interface SagaRepository extends ReactiveCrudRepository<Saga, UUID> {

    Flux<Saga> findByStatusIn(Collection<SagaStatus> statuses);

}
