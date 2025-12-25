package aston.lab.notificationsserver.service

import aston.lab.notificationsserver.data.model.enums.Channel

interface NotificationServiceRegistry {

    fun getSender(channel: Channel): NotificationSenderService
}
