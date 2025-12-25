package aston.lab.notificationsserver.service.impl

import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.service.NotificationSenderService
import org.springframework.stereotype.Service

/*
TBD. Реализация будет добавлена позже
*/
@Service
class EmailNotificationSender() : NotificationSenderService {

    override fun getChannel(): Channel {
        return Channel.EMAIL
    }

    override fun sendNotification(message: String?) {

    }
}
