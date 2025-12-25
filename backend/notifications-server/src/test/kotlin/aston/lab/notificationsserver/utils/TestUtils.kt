package aston.lab.notificationsserver.utils

import aston.lab.notificationsserver.data.model.Notification
import aston.lab.notificationsserver.data.model.Template
import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import aston.lab.notificationsserver.data.model.enums.Status
import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.dto.response.NotificationResponseDto
import java.time.LocalDateTime
import java.util.UUID
import kotlin.random.Random

private val kafkaBody = """{
        "channel": "email",
        "recipient": "ivanov22@mail.com",
        "phoneNumber": "+73536402326", 
        "body": {
            "requestId": "84f3ee04-96f1-4c9c-993c-3ca3bf0907d1",
            "mainRequestId": "111000001000",
            "nameClient": "ООО 'ИТехнологии'",
            "status": "Отказ по инициативе банка"
        }
    }"""
private fun templateEntityInit(rnd: Int = 0): Template {

    return Template(
        UUID.randomUUID(),
        TemplateName.entries.toTypedArray().random(Random(rnd)),
        "name${rnd}",
        "description${rnd}",
        "title${rnd}"
    )
}


private fun notificationEntityInit(rnd: Int = 0): Notification {
    val notificationUUID = UUID.randomUUID()

    return Notification(
        notificationUUID,
        Status.SENT,
        Channel.PUSH,
        LocalDateTime.now(),
        LocalDateTime.now(),
        templateEntityInit(rnd),
        "${rnd}@mail",
        phoneNumber = "+73536402326",
        kafkaBody = kafkaBody,
        serviceSource = ServiceSource.LOAN_REQUEST

    )
}


fun notificationResponseDtoInit(rnd: Int = 0): NotificationResponseDto {

    val notification = notificationEntityInit(rnd)

    return NotificationResponseDto(
        notification.id,
        notification.recipient,
        notification.sentTime,
        notification.createTime,
        notification.template.templateName,
        notification.status
    )
}
