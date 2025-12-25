package aston.lab.notificationsserver.mapper

import aston.lab.notificationsserver.data.model.Notification
import aston.lab.notificationsserver.data.model.Template
import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import aston.lab.notificationsserver.data.model.enums.Status
import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.dto.response.NotificationResponseDto
import aston.lab.notificationsserver.dto.response.NotificationsPageResponseDto
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertEquals
import org.mapstruct.factory.Mappers
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.time.LocalDateTime
import java.util.*

class NotificationMapperTest {

    private val mapper: NotificationMapper = Mappers.getMapper(NotificationMapper::class.java)

    private val kafkaBody = """{
        "channel": "email",
        "recipient": "ivanov22@mail.com",
        "phoneNumber": "+73536402326", 
        "body": {
            "requestId": "84f3ee04-96f1-4c9c-993c-3ca3bf0907d1",
            "mainRequestId": "111000001000",
            "nameClient": "ООО 'ИТехнологии'",
            "status": "Отказ по инициативе банка"
        }
    }"""

    @Test
    fun `notificationToNotificationResponseDto maps fields correctly`() {
        val template = Template(
            templateName = TemplateName.LOAN_REQUEST_STATUS_CHANGED,
            templateDescription = "desc",
            title = "t",
            content = "c",
            notifications = mutableListOf()
        )

        val notification = Notification(
            id = UUID.randomUUID(),
            status = Status.SENT,
            channel = Channel.EMAIL,
            sentTime = LocalDateTime.of(2023, 1, 1, 0, 0),
            createTime = LocalDateTime.of(2023, 1, 1, 0, 0),
            template = template,
            recipient = "a@test.com",
            kafkaBody = kafkaBody,
            serviceSource = ServiceSource.LOAN_REQUEST
        )

        val dto: NotificationResponseDto = mapper.notificationToNotificationResponseDto(notification)
        assertEquals(TemplateName.LOAN_REQUEST_STATUS_CHANGED, dto.templateName)
        assertEquals(Status.SENT, dto.status)
        assertEquals("a@test.com", dto.recipient)
        assertEquals(notification.createTime, dto.createTime)
    }

    @Test
    fun `pageToNotificationsPageResponseDto maps page correctly`() {
        val template = Template(
            templateName = TemplateName.LOAN_REQUEST_STATUS_CHANGED,
            templateDescription = "desc",
            title = "t",
            content = "c",
            notifications = mutableListOf()
        )

        val notification = Notification(
            id = UUID.randomUUID(),
            status = Status.SENT,
            channel = Channel.EMAIL,
            sentTime = LocalDateTime.of(2023, 1, 1, 0, 0),
            createTime = LocalDateTime.of(2023, 1, 1, 0, 0),
            template = template,
            recipient = "a@test.com",
            kafkaBody = kafkaBody,
            serviceSource = ServiceSource.LOAN_REQUEST
        )

        val page = PageImpl(listOf(notification), PageRequest.of(0, 10), 1)
        val dto: NotificationsPageResponseDto = mapper.pageToNotificationsPageResponseDto(page)
        assertEquals(1, dto.totalPages)
        assertEquals(1, dto.currentPage)
        assertNotNull(dto.notifications)
        assertEquals(1, dto.notifications.size)
        assertEquals(TemplateName.LOAN_REQUEST_STATUS_CHANGED, dto.notifications[0].templateName)
    }
}
