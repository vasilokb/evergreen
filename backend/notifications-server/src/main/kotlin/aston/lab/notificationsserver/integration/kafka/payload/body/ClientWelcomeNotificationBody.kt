package aston.lab.notificationsserver.integration.kafka.payload.body

data class ClientWelcomeNotificationBody(

    val nameClient: String,

    val fullName: String,

    val inn: String,

    val ogrn: String
)
