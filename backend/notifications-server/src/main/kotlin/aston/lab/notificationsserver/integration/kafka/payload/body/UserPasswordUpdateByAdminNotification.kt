package aston.lab.notificationsserver.integration.kafka.payload.body

data class UserPasswordUpdateByAdminNotification(

    val login: String,

    val message: String
)
