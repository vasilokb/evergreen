package aston.lab.notificationsserver.integration.kafka.handler

import aston.lab.notificationsserver.data.model.enums.StatusAccount
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import aston.lab.notificationsserver.service.CurrentAccountStatusMessageFactory
import aston.lab.notificationsserver.service.NotificationServiceRegistry
import org.springframework.stereotype.Component

// Стоит изменить реализацию. Вместо MessageFactory использовать сообщение из Template.
@Component
class CurrentAccountStatusHandler(
    private val senderRegistry: NotificationServiceRegistry,
    private val messageFactory: CurrentAccountStatusMessageFactory
) {

    fun handle(event: KafkaMessageDto<Map<String, String>>) {
        val channel = event.value.channel

        val statusAccount = StatusAccount.valueOf(
            event.value.body["status"]
            ?: throw IllegalArgumentException("Account status can't be null"))

        val message = messageFactory.createMessage(statusAccount)

        val sender = senderRegistry.getSender(channel)

        sender.sendNotification(message)
    }
}