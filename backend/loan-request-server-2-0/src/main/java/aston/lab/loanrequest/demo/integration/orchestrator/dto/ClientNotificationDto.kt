package aston.lab.loanrequest.demo.integration.orchestrator.dto

import java.util.UUID

data class ClientNotificationDto(
    var clientId: UUID,
    var recipient: String,
    var phoneNumber: String
)