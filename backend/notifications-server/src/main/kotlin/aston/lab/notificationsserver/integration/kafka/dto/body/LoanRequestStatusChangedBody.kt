package aston.lab.notificationsserver.integration.kafka.dto.body

import jakarta.validation.constraints.NotBlank
import java.util.UUID

data class LoanRequestStatusChangedBody(
    val requestId: UUID,

    @field:NotBlank
    val mainRequestId: String,

    @field:NotBlank
    val nameClient: String,

    @field:NotBlank
    val status: String,
)