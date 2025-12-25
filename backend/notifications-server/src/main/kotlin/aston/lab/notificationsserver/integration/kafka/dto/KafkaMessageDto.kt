package aston.lab.notificationsserver.integration.kafka.dto

import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import java.time.LocalDateTime
import java.util.*

data class KafkaMessageDto<T>(

    val key: String? = null,

    @field:Valid
    @field:NotNull
    val headers: Headers,

    @field:Valid
    @field:NotNull
    val value: Value<T>,
) {
    data class Headers(
        @field:NotNull
        val notificationId: UUID,

        @field:NotNull
        val createTimestamp: LocalDateTime,

        @field:NotNull
        val serviceSource: ServiceSource,
    )

    data class Value<T>(

        val channel: Channel,

        @field:NotBlank
        @field:Email
        val recipient: String,

        @field:NotBlank
        @field:Pattern(regexp = "^\\+?[1-9]\\d{1,14}\$")
        val phoneNumber: String,

        @field:Valid
        @field:NotNull
        val body: T,
    )

}