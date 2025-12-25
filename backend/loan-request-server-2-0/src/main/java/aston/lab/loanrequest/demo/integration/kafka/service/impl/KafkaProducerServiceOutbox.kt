package aston.lab.loanrequest.demo.integration.kafka.service.impl

import aston.lab.loanrequest.demo.configuration.kafka.Topic
import aston.lab.loanrequest.demo.configuration.kafka.properties.TopicProperties
import aston.lab.loanrequest.demo.integration.kafka.message.structure.KafkaBody
import aston.lab.loanrequest.demo.integration.kafka.message.structure.Value
import aston.lab.loanrequest.demo.integration.kafka.outbox.service.OutboxService
import aston.lab.loanrequest.demo.integration.kafka.service.KafkaProducerService
import aston.lab.loanrequest.demo.integration.kafka.service.mapper.ClientNotificationDtoToValue
import aston.lab.loanrequest.demo.integration.orchestrator.dto.ClientNotificationDto
import aston.lab.loanrequest.demo.integration.orchestrator.service.OrchestratorService
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import java.util.*

@ConditionalOnProperty(
    prefix = "app.kafka-outbox",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = false
)
@Service
class KafkaProducerServiceOutbox(
    private val orchestratorService: OrchestratorService,
    private val clientNotificationDtoToValue: ClientNotificationDtoToValue,
    private val outboxService: OutboxService,
    private val topicProperties: TopicProperties
) : KafkaProducerService {
    private val log: Logger = LoggerFactory.getLogger(KafkaProducerServiceImpl::class.java)

    override fun sendMessageIntoResponseStatusTopic(kafkaBody: KafkaBody, clientId: UUID, topic: Topic) {
        val topicName = topicProperties.getTopic(topic.description)
        val client: List<UUID> = listOf(clientId)
        val requestId = UUID.randomUUID()
        val notificationChannels: ClientNotificationDto =
            orchestratorService.getClientNotificationChannels(client, requestId).first()
        val value: Value = clientNotificationDtoToValue.toValue(notificationChannels, kafkaBody)
        outboxService.saveEvent(topicName, value)
    }
}