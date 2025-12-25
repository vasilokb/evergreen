package aston.lab.notificationsserver.dto.response

import aston.lab.notificationsserver.data.model.enums.Status
import aston.lab.notificationsserver.data.model.enums.TemplateName
import java.time.LocalDateTime
import java.util.UUID

data class NotificationResponseDto(

    val id: UUID? = null,

    val recipient: String,

    val sentTime: LocalDateTime? = null,

    val createTime: LocalDateTime? = null,

    val templateName: TemplateName,

    val status: Status
)
