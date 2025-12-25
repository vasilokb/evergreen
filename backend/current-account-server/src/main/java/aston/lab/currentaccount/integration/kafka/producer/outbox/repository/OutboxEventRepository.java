package aston.lab.currentaccount.integration.kafka.producer.outbox.repository;

import aston.lab.currentaccount.integration.kafka.producer.outbox.model.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Query(value = """
    SELECT * FROM outbox_event 
    ORDER BY created_at ASC 
    LIMIT :limit
    FOR UPDATE SKIP LOCKED
    """, nativeQuery = true)
    List<OutboxEvent> findForUpdateSkipLocked(@Param("limit") int limit);
}