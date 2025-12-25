package aston.lab.notificationsserver.integration.util

import aston.lab.notificationsserver.data.model.Notification
import aston.lab.notificationsserver.data.model.Template
import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import aston.lab.notificationsserver.data.model.enums.Status
import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.data.repository.NotificationsRepository
import aston.lab.notificationsserver.data.repository.TemplateRepository
import aston.lab.notificationsserver.dto.request.NotificationFilterParams
import aston.lab.notificationsserver.integration.AbstractIntegrationTest
import aston.lab.notificationsserver.utils.NotificationSpecifications
import kotlin.test.assertEquals
import kotlin.test.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach


class NotificationSpecificationsIT(
    val notificationsRepository: NotificationsRepository,
    val templateRepository: TemplateRepository,
) : AbstractIntegrationTest(){
    private lateinit var loanRequestTemplate: Template
    private lateinit var currentAccountTemplate: Template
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

    @BeforeEach
    fun setData(){
        val lrTemplate = Template(
            templateName = TemplateName.LOAN_REQUEST_STATUS_CHANGED,
            templateDescription = "desc",
            title = "title",
            content = "content",
        )
        val caTemplate = Template(
            templateName = TemplateName.CURRENT_ACCOUNT_STATUS_CHANGED,
            templateDescription = "desc",
            title = "title",
            content = "content",
        )
        templateRepository.saveAllAndFlush(listOf(lrTemplate, caTemplate))
        currentAccountTemplate = caTemplate
        loanRequestTemplate = lrTemplate
    }

    @AfterEach
    fun dropDb(){
        templateRepository.deleteAll()
        notificationsRepository.deleteAll()
    }

    private fun createNotification(
        status: Status,
        template: Template,
        email: String,
        sent: LocalDateTime,
        created: LocalDateTime,
        serviceSource: ServiceSource,
        phoneNumber: String,
    ): Notification {
        return Notification(
            id = UUID.randomUUID(),
            status = status,
            channel = Channel.EMAIL,
            sentTime = sent,
            createTime = created,
            template = template,
            recipient = email,
            kafkaBody = kafkaBody,
            serviceSource = serviceSource,
            phoneNumber = phoneNumber,
        )
    }

    @Test
    fun `filter by status`() {
        val n1 = createNotification(
            Status.SENT,
            loanRequestTemplate,
            "a@test.com",
            LocalDateTime.now(),
            LocalDateTime.now(),
            ServiceSource.LOAN_REQUEST,
            "+4444"
        )
        val n2 = createNotification(
            Status.ERROR,
            currentAccountTemplate,
            "b@test.com",
            LocalDateTime.now(),
            LocalDateTime.now(),
            ServiceSource.CURRENT_ACCOUNT,
            "+4444"
        )
        notificationsRepository.saveAll(listOf(n1, n2))

        val spec = NotificationSpecifications.getSpecifications(NotificationFilterParams(status = "SENT"))
        val result = notificationsRepository.findAll(spec)

        assertEquals(1, result.size)
        assertEquals(Status.SENT, result[0].status)
    }

    @Test
    fun `filter by templateName`() {
        val n1 = createNotification(
            Status.SENT,
            loanRequestTemplate,
            "a@test.com",
            LocalDateTime.now(),
            LocalDateTime.now(),
            ServiceSource.LOAN_REQUEST,
            "+4444"
        )
        val n2 = createNotification(
            Status.SENT,
            currentAccountTemplate,
            "b@test.com",
            LocalDateTime.now(),
            LocalDateTime.now(),
            ServiceSource.CURRENT_ACCOUNT,
            "+4444"
        )
        notificationsRepository.saveAll(listOf(n1, n2))

        val spec =
            NotificationSpecifications.getSpecifications(NotificationFilterParams(templateName = TemplateName.LOAN_REQUEST_STATUS_CHANGED.name))
        val result = notificationsRepository.findAll(spec)

        assertEquals(1, result.size)
        assertEquals(TemplateName.LOAN_REQUEST_STATUS_CHANGED, result[0].template.templateName)
    }

    @Test
    fun `filter by email`() {
        val n1 = createNotification(
            Status.SENT,
            loanRequestTemplate,
            "target@test.com",
            LocalDateTime.now(),
            LocalDateTime.now(),
            ServiceSource.LOAN_REQUEST,
            "+4444"
        )
        val n2 = createNotification(
            Status.SENT,
            currentAccountTemplate,
            "other@test.com",
            LocalDateTime.now(),
            LocalDateTime.now(),
            ServiceSource.CURRENT_ACCOUNT,
            "+4444"
        )
        notificationsRepository.saveAll(listOf(n1, n2))

        val spec = NotificationSpecifications.getSpecifications(NotificationFilterParams(email = "target@test.com"))
        val result = notificationsRepository.findAll(spec)

        assertEquals(1, result.size)
        assertEquals("target@test.com", result[0].recipient)
    }

    @Test
    fun `filter by createTime`() {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        val n1 = createNotification(
            Status.SENT,
            loanRequestTemplate,
            "a@test.com",
            LocalDateTime.now(),
            today.atStartOfDay(),
            ServiceSource.LOAN_REQUEST,
            "+4444"
        )
        val n2 = createNotification(
            Status.SENT,
            currentAccountTemplate,
            "b@test.com",
            LocalDateTime.now(),
            yesterday.atStartOfDay(),
            ServiceSource.CURRENT_ACCOUNT,
            "+4444"
        )
        notificationsRepository.saveAll(listOf(n1, n2))

        val spec = NotificationSpecifications.getSpecifications(NotificationFilterParams(dataCreate = today))
        val result = notificationsRepository.findAll(spec)

        assertEquals(1, result.size)
        assertEquals(today.atStartOfDay(), result[0].createTime)
    }

    @Test
    fun `filter by sentTime`() {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        val n1 = createNotification(
            Status.SENT,
            loanRequestTemplate,
            "a@test.com",
            today.atStartOfDay(),
            LocalDateTime.now(),
            ServiceSource.LOAN_REQUEST,
            "+4444"
        )
        val n2 = createNotification(
            Status.SENT,
            currentAccountTemplate,
            "b@test.com",
            yesterday.atStartOfDay(),
            LocalDateTime.now(),
            ServiceSource.LOAN_REQUEST,
            "+4444"
        )
        notificationsRepository.saveAll(listOf(n1, n2))

        val spec = NotificationSpecifications.getSpecifications(NotificationFilterParams(dataSent = today))
        val result = notificationsRepository.findAll(spec)

        assertEquals(1, result.size)
        assertEquals(today.atStartOfDay(), result[0].sentTime)
    }
}
