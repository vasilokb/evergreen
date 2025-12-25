package aston.lab.notificationsserver.service.impl

import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.service.NotificationSenderService
import aston.lab.notificationsserver.service.NotificationServiceRegistry
import org.springframework.stereotype.Service

@Service
class NotificationServiceRegistryImpl(
    notificationSenders: List<NotificationSenderService>
) : NotificationServiceRegistry {

    private val senders: Map<Channel, NotificationSenderService> =
        notificationSenders.associateBy { it.getChannel() }

    override fun getSender(channel: Channel): NotificationSenderService {
        return senders[channel]
            ?: throw IllegalArgumentException("Unsupported notification channel: $channel")
    }
}
