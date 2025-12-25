package aston.lab.notificationsserver.config.constant

import aston.lab.notificationsserver.exception.MissingKafkaHeaderException
import org.apache.kafka.common.header.Headers

object CustomKafkaHeaders {

    const val NOTIFICATION_ID = "notificationId"
    const val CREATE_TIMESTAMP = "createTimestamp"
    const val SERVICE_SOURCE = "serviceSource"

    fun getHeaderByName(headers: Headers, name: String): String {
        val res = headers.lastHeader(name)?.value()
            ?: throw MissingKafkaHeaderException("В Kafka-сообщении отсутствует ожидаемый header: $name")
        return String(res)
    }
}