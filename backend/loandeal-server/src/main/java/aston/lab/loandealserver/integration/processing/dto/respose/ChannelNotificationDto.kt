package aston.lab.loandealserver.integration.processing.dto.respose

import java.util.UUID

data class ChannelNotificationDto(
    var clientId: UUID,
    var recipient: String,
    var phoneNumber: String
)
