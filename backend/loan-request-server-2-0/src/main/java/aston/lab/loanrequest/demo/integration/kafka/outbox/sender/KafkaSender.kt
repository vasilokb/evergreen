package aston.lab.loanrequest.demo.integration.kafka.outbox.sender

import aston.lab.loanrequest.demo.configuration.retry.RetryConfig
import aston.lab.loanrequest.demo.exception.KafkaMessageNotSentException
import org.apache.kafka.clients.producer.ProducerRecord
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.SendResult
import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Retryable
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.time.OffsetDateTime
import java.util.UUID
import java.util.concurrent.ExecutionException

@ConditionalOnProperty(
    prefix = "app.kafka-outbox",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = false
)
@Service
class KafkaSender(
    private val template: KafkaTemplate<String, String>
) {
    private val log = LoggerFactory.getLogger(KafkaSender::class.java)

    @Retryable(
        value = [KafkaMessageNotSentException::class],
        maxAttempts = RetryConfig.Companion.MAX_ATTEMPTS,
        backoff = Backoff(
            delay = RetryConfig.Companion.DELAY,
            multiplier = RetryConfig.Companion.MULTIPLIER,
            maxDelay = RetryConfig.Companion.MAX_DELAY
        )
    )
    fun send(topic: String, payload: String) {
        val record: ProducerRecord<String, String> = ProducerRecord(topic, payload)
        record.headers().add("notificationId", UUID.randomUUID().toString().toByteArray(StandardCharsets.UTF_8))
        record.headers().add("createTimestamp", OffsetDateTime.now().toString().toByteArray(StandardCharsets.UTF_8))

        try {
            val result: SendResult<String, String> = template.send(record).get()
            log.info(
                "Message to topic {} sent: {} on partition {} with offset {}",
                topic,
                payload,
                result.recordMetadata.partition(),
                result.recordMetadata.offset()
            )
        } catch (e: Exception) {
            when (e) {
                is InterruptedException -> {
                    Thread.currentThread().interrupt()
                    log.error("Interrupted while sending message", e)
                    throw KafkaMessageNotSentException("Kafka interrupted", e)
                }
                is ExecutionException -> {
                    log.error("Failed to send message to topic $topic: $payload", e)
                    throw KafkaMessageNotSentException("Failed to send message to topic $topic", e.cause ?: e)
                }
                else -> throw e
            }
        }
    }
}