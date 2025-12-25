package aston.lab.notificationsserver.integration.kafka.payload

data class MessagePayload<T>(

    val channel: String,

    val recipient: String,

    val body: T
)
