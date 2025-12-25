package aston.lab.loanrequest.demo.integration.kafka.service.impl

import aston.lab.loanrequest.demo.configuration.kafka.Topic
import aston.lab.loanrequest.demo.configuration.kafka.properties.TopicProperties
import aston.lab.loanrequest.demo.configuration.retry.RetryConfig
import aston.lab.loanrequest.demo.data.constant.HeaderName
import aston.lab.loanrequest.demo.integration.kafka.message.structure.KafkaBody
import aston.lab.loanrequest.demo.integration.kafka.message.structure.Value
import aston.lab.loanrequest.demo.integration.kafka.service.KafkaProducerService
import aston.lab.loanrequest.demo.integration.kafka.service.mapper.ClientNotificationDtoToValue
import aston.lab.loanrequest.demo.integration.orchestrator.dto.ClientNotificationDto
import aston.lab.loanrequest.demo.integration.orchestrator.service.OrchestratorService
import feign.FeignException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Primary
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.Message
import org.springframework.messaging.support.MessageBuilder
import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Recover
import org.springframework.retry.annotation.Retryable
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.*

@Service
class KafkaProducerServiceImpl(
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    private val orchestratorService: OrchestratorService,
    private val clientNotificationDtoToValue: ClientNotificationDtoToValue,
    private val topicProperties: TopicProperties,
) : KafkaProducerService {

    companion object {
        private val log: Logger = LoggerFactory.getLogger(KafkaProducerServiceImpl::class.java)
        private const val SERVICE_SOURCE_NAME = "MS LoanRequest"
    }

    @Retryable(
        value = [FeignException::class],
        maxAttempts = RetryConfig.MAX_ATTEMPTS,
        backoff = Backoff(
            delay = RetryConfig.DELAY,
            multiplier = RetryConfig.MULTIPLIER,
            maxDelay = RetryConfig.MAX_DELAY
        )
    )
    override fun sendMessageIntoResponseStatusTopic(kafkaBody: KafkaBody, clientId: UUID, topic: Topic) {
        val topicName = topicProperties.getTopic(topic.description)
        val event = createStatusEvent(kafkaBody, clientId, topicName)
        sendEventToKafka(event)
    }

    fun createStatusEvent(kafkaBody: KafkaBody, clientId: UUID, topic: String): Message<Value> {
        val client: List<UUID> = listOf(clientId)
        val requestId = UUID.randomUUID()
        val notificationChannels: ClientNotificationDto =
            orchestratorService.getClientNotificationChannels(client, requestId).first()
        val value: Value = clientNotificationDtoToValue.toValue(notificationChannels, kafkaBody)
        return MessageBuilder.withPayload(value).setHeader(KafkaHeaders.TOPIC, topic)
            .setHeader(HeaderName.NOTIFICATION_ID.headerName, UUID.randomUUID().toString().toByteArray())
            .setHeader(HeaderName.CREATE_TIMESTAMP.headerName, Instant.now().toString().toByteArray())
            .setHeader(HeaderName.SERVICE_SOURCE.headerName, SERVICE_SOURCE_NAME.toByteArray(Charsets.UTF_8))
            .build()
    }

    fun sendEventToKafka(event: Message<*>) {
        log.info("Отправка сообщения $event")
        kafkaTemplate.send(event).whenComplete { _, ex ->
            if (ex != null) {
                log.error("Ошибка отправки $event")
            } else {
                log.info("Успешная отправка $event")
            }
        }
    }

    @Recover
    fun recoverFromFeignException(e: FeignException, kafkaBody: KafkaBody, clientId: UUID, topic: String) {
        log.error(
            "Ошибка формирования сообщения для kafka KafkaBody: $kafkaBody. Ошибка запроса к orchestratorService:", e
        )
    }
}