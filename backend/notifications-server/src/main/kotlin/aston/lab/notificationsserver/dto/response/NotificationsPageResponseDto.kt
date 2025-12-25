package aston.lab.notificationsserver.dto.response

data class NotificationsPageResponseDto(

    val totalPages: Long,

    val currentPage: Int,

    val notifications: List<NotificationResponseDto>
)
