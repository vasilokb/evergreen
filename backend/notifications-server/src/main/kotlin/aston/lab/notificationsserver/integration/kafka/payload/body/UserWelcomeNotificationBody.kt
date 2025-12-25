package aston.lab.notificationsserver.integration.kafka.payload.body

import java.util.UUID

data class UserWelcomeNotificationBody(

    val id: UUID,

    val firstName: String,

    val middleName: String,

    val lastName: String,

    val password: String
)
