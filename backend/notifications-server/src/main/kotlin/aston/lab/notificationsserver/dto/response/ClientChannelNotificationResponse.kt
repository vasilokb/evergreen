package aston.lab.notificationsserver.dto.response

import aston.lab.notificationsserver.data.model.enums.Channel
import java.util.UUID

data class ClientChannelNotificationResponse(
    val clientId: UUID,
    val channel: Channel,
    val contact: String
) {
}