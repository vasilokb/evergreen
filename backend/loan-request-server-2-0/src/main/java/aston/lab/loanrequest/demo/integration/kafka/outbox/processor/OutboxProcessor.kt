package aston.lab.loanrequest.demo.integration.kafka.outbox.processor

import aston.lab.loanrequest.demo.integration.kafka.outbox.configuration.OutboxProperties
import aston.lab.loanrequest.demo.integration.kafka.outbox.repository.OutboxRepository
import aston.lab.loanrequest.demo.integration.kafka.outbox.sender.KafkaSender
import jakarta.annotation.PostConstruct
import jakarta.transaction.Transactional
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service


@Service
@ConditionalOnProperty(
    prefix = "app.kafka-outbox",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = false
)
class OutboxProcessor(
    private val repo: OutboxRepository,
    private val kafkaSender: KafkaSender,
    outboxProperties: OutboxProperties
) {
    private val batchSize: Int = outboxProperties.eventsPerWork
    private val workingDelayMs: Int = outboxProperties.delayMs
    private val initialDelayMs: Int = outboxProperties.initialDelayMs
    private val log: Logger = LoggerFactory.getLogger(OutboxProcessor::class.java)

    @PostConstruct
    fun init() {
        System.out.println("Outbox processor initiated with batch size: $batchSize, working delay ms: $workingDelayMs, initial delay ms: $initialDelayMs")
    }

    @Scheduled(fixedDelayString = "\${app.kafka-outbox.delay-ms}",
        initialDelayString = "\${app.kafka-outbox.initial-delay-ms}")
    @Transactional
    fun process() {
        log.info("Processing outbox, target: $batchSize events")
        val events = repo.findForUpdateSkipLocked(batchSize)
        log.info("Processing ${events.size} events")
        for (event in events){
            try{
                kafkaSender.send(event.topic, event.payload)
                repo.delete(event)
            }catch(e: Exception){
                log.error("An error occured while outbox working")
            }
        }
        log.info("OutboxProcessor finished, unprocessed events: " + repo.count())
    }
}