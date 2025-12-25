package aston.lab.notificationsserver.service

import aston.lab.notificationsserver.data.model.enums.Channel

interface NotificationSenderService {

    fun getChannel(): Channel

    fun sendNotification(message: String?)
}
