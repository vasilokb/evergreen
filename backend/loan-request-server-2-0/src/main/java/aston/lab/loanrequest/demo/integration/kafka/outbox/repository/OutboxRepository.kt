
package aston.lab.loanrequest.demo.integration.kafka.outbox.repository

import aston.lab.loanrequest.demo.integration.kafka.outbox.model.OutboxEvent
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@ConditionalOnProperty(
    prefix = "app.kafka-outbox",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = false
)
@Repository
interface OutboxRepository: JpaRepository<OutboxEvent, Long> {

    @Query(
        value = """
    SELECT * FROM outbox_event 
    ORDER BY created_at ASC 
    LIMIT :limit
    FOR UPDATE SKIP LOCKED
    """, nativeQuery = true
    )
    fun findForUpdateSkipLocked(@Param("limit") limit : Int): List<OutboxEvent>
}
