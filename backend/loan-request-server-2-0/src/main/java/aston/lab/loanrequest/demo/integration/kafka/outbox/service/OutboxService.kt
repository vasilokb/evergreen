package aston.lab.loanrequest.demo.integration.kafka.outbox.service

import aston.lab.loanrequest.demo.integration.kafka.outbox.model.OutboxEvent
import aston.lab.loanrequest.demo.integration.kafka.outbox.repository.OutboxRepository
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service

@ConditionalOnProperty(
    prefix = "app.kafka-outbox",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = false
)
@Service
class OutboxService(
    private val repo : OutboxRepository,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(OutboxService::class.java)

    fun saveEvent(topic: String, payload: Any) {
        val payloadString = objectMapper.writeValueAsString(payload)
        val outboxEvent = repo.save(
            OutboxEvent(
                topic = topic,
                payload = payloadString
            )
        )
        log.info("Outbox event saved with id: ${outboxEvent.id}, topic: $topic")
    }
}