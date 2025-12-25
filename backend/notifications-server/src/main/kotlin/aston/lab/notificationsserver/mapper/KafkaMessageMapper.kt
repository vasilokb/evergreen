package aston.lab.notificationsserver.mapper

import aston.lab.notificationsserver.config.constant.CustomKafkaHeaders
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validator
import java.time.ZonedDateTime
import java.util.*
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.stereotype.Component

@Component
class KafkaMessageMapper(
    private val mapper: ObjectMapper,
    private val validator: Validator
) {
    fun <T> toDto(
        message: ConsumerRecord<String, String>,
        valueType: TypeReference<KafkaMessageDto.Value<T>>
    ): KafkaMessageDto<T> {
        val notificationIdString =
            CustomKafkaHeaders.getHeaderByName(message.headers(), CustomKafkaHeaders.NOTIFICATION_ID)
        val createTimestampString =
            CustomKafkaHeaders.getHeaderByName(message.headers(), CustomKafkaHeaders.CREATE_TIMESTAMP)
        val serviceSourceString =
            CustomKafkaHeaders.getHeaderByName(message.headers(), CustomKafkaHeaders.SERVICE_SOURCE)
        val value = mapper.readValue(message.value(), valueType)
        val dto = KafkaMessageDto(
            key = message.key(),
            headers = KafkaMessageDto.Headers(
                notificationId = UUID.fromString(notificationIdString),
                createTimestamp = ZonedDateTime.parse(createTimestampString).toLocalDateTime(),
                serviceSource = ServiceSource.fromDescription(serviceSourceString)
            ),
            value = value
        )
        val invalidations = validator.validate(dto)
        if (invalidations.isNotEmpty()) {
            throw ConstraintViolationException(invalidations)
        }
        return dto
    }
}
