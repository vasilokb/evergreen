package aston.lab.notificationsserver.mapper

import aston.lab.notificationsserver.data.model.Notification
import aston.lab.notificationsserver.dto.response.NotificationResponseDto
import aston.lab.notificationsserver.dto.response.NotificationsPageResponseDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.NullValuePropertyMappingStrategy
import org.mapstruct.ReportingPolicy
import org.springframework.data.domain.Page

@Mapper(
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
    componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface NotificationMapper {

    @Mapping(source = "template.templateName", target = "templateName")
    fun notificationToNotificationResponseDto(notification: Notification): NotificationResponseDto

    @Mapping(expression = "java(page.getTotalPages())", target = "totalPages")
    @Mapping(expression = "java(page.getNumber() + 1)", target = "currentPage")
    @Mapping(source = "content", target = "notifications", conditionExpression = "java(page.getContent().size()>=0)")
    fun pageToNotificationsPageResponseDto(page: Page<Notification>): NotificationsPageResponseDto
}
