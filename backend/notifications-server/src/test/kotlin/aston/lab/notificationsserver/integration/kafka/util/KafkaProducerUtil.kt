package aston.lab.notificationsserver.integration.kafka.util

import aston.lab.notificationsserver.config.constant.CustomKafkaHeaders
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import com.fasterxml.jackson.databind.ObjectMapper
import java.time.ZoneOffset
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.common.header.internals.RecordHeader

object KafkaProducerUtil {

    private val mapper = ObjectMapper()

    fun createMessage(
        isValid: Boolean,
        topic: String,
        messageDto: KafkaMessageDto<*>
    ): ProducerRecord<String, String> {
        var serviceSource = messageDto.headers.serviceSource.description
        if (!isValid) {
            serviceSource = "invalid"
        }
        val valueJson = mapper.writeValueAsString(messageDto.value)
        val record = ProducerRecord<String, String>(topic, valueJson)
        record.headers()
            .add(
                RecordHeader(
                    CustomKafkaHeaders.NOTIFICATION_ID,
                    messageDto.headers.notificationId.toString().toByteArray()
                )
            )
        record.headers().add(RecordHeader(CustomKafkaHeaders.SERVICE_SOURCE, serviceSource.toByteArray()))
        record.headers()
            .add(
                RecordHeader(
                    CustomKafkaHeaders.CREATE_TIMESTAMP,
                    messageDto.headers.createTimestamp.atOffset(ZoneOffset.UTC).toString().toByteArray()
                )
            )
        return record
    }

}