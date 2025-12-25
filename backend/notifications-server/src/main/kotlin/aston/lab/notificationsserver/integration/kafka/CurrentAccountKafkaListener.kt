package aston.lab.notificationsserver.integration.kafka

import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import aston.lab.notificationsserver.integration.kafka.handler.CurrentAccountStatusHandler
import aston.lab.notificationsserver.mapper.KafkaMessageMapper
import aston.lab.notificationsserver.service.NotificationsService
import com.fasterxml.jackson.core.type.TypeReference
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class CurrentAccountKafkaListener(
    private val notificationsService: NotificationsService,
    private val kafkaMessageMapper: KafkaMessageMapper,
    private val currentAccountStatusHandler: CurrentAccountStatusHandler
) {

    @KafkaListener(
        topics = [
            "\${spring.kafka.topic.current-account.active-status}",
            "\${spring.kafka.topic.current-account.under-review-status}",
            "\${spring.kafka.topic.current-account.blocked-status}",
            "\${spring.kafka.topic.current-account.awaiting-confirmation-status}",
            "\${spring.kafka.topic.current-account.closed-status}"
        ],
        groupId = "current-account-notification-group",
        containerFactory = "kafkaListenerContainerFactory"
    )
    fun consume(message: ConsumerRecord<String, String>) {
        val kafkaMessageDto = kafkaMessageMapper.toDto(
            message,
            object : TypeReference<KafkaMessageDto.Value<Map<String, String>>>() {})
        notificationsService.saveByKafkaMessage(kafkaMessageDto, TemplateName.CURRENT_ACCOUNT_STATUS_CHANGED)
        currentAccountStatusHandler.handle(kafkaMessageDto)
    }
}
