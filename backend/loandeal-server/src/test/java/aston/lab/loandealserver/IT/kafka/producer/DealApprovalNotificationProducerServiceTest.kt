package aston.lab.loandealserver.IT.kafka.producer

import aston.lab.loandealserver.data.constant.AgreementStatus
import aston.lab.loandealserver.data.constant.FormOwnership
import aston.lab.loandealserver.data.constant.Purpose
import aston.lab.loandealserver.data.constant.Status
import aston.lab.loandealserver.data.model.CurAcc
import aston.lab.loandealserver.data.model.DealLimit
import aston.lab.loandealserver.data.model.DealRequest
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.integration.kafka.dto.DealApprovalMessageDto
import aston.lab.loandealserver.integration.kafka.producer.DealApprovalNotificationProducerService
import aston.lab.loandealserver.integration.processing.dto.respose.ChannelNotificationDto
import aston.lab.loandealserver.integration.processing.service.ProcessingService
import aston.lab.loandealserver.service.DealApprovalNotificationService
import aston.lab.loandealserver.service.mapper.DealApprovalNotificationDtoMapper
import io.mockk.every
import io.mockk.mockk
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.apache.kafka.clients.producer.MockProducer
import org.apache.kafka.common.serialization.StringSerializer
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.serializer.JsonSerializer

class DealApprovalNotificationProducerServiceTest {

    private lateinit var mockProducer: MockProducer<String, DealApprovalMessageDto>
    private lateinit var dealApprovalNotificationService: DealApprovalNotificationService
    private val processingService: ProcessingService = mockk()

    private val testCurAcc =
        CurAcc("40702810700035964668", "ПАО EverGreen", "044525225", "773601001", "EVGRRUMS")

    private val testDealLimit =
        DealLimit(
            UUID.fromString("19f3ee06-96f1-4c9c-993c-3ca3bf0907d5"),
            BigDecimal.valueOf(10000000.00),
            BigDecimal.valueOf(21.00),
            24,
            BigDecimal.valueOf(5000000.00)
        )

    private val testDealRequest =
        DealRequest(
            "111000001000_3",
            111000001000,
            BigDecimal.valueOf(10000000.00),
            Purpose.BUSINESS_EXPANSION,
            "ООО 'ИТехнологии'",
            "1234567890",
            FormOwnership.OOO,
            "1234567890123",
            "62.01"
        )

    private val testLoanDeal =
        LoanDeal(
            UUID.fromString("412e8401-e29b-41d4-a716-347645440001"),
            testDealRequest,
            testDealLimit,
            testCurAcc,
            "EVG-0101-0001-001",
            OffsetDateTime.now(),
            OffsetDateTime.now().plusDays(7),
            12,
            "Аннуитетный платеж",
            Status.UNDER_APPROVAL,
            UUID.fromString("550e8400-e29b-41d4-a716-446655440012"),
            true,
            AgreementStatus.NOT_AGREED,
            "Отказано по причине банкротства клиента",
            UUID.randomUUID()
        )

    private val channelNotificationDto =
        ChannelNotificationDto(
            clientId = UUID.randomUUID(),
            recipient = "ivanov@example.com",
            phoneNumber = "912-514-18-17"
        )

    @BeforeEach
    fun setUp() {
        mockProducer = MockProducer(true, StringSerializer(), JsonSerializer())

        val kafkaTemplate = KafkaTemplate { mockProducer }.apply { defaultTopic = "test.topic" }

        every {
            processingService.getChannelNotificationClient(testLoanDeal.dealRequest!!.subRequestId)
        } returns channelNotificationDto

        val dealApprovalNotificationDtoMapper = DealApprovalNotificationDtoMapper()
        dealApprovalNotificationService =
            DealApprovalNotificationProducerService(
                kafkaTemplate,
                dealApprovalNotificationDtoMapper,
                processingService
            )
    }

    @Test
    fun testSendDealApproval_whenGivenValidMessage_successSendKafkaMessage() {
        dealApprovalNotificationService.sendNotification(testLoanDeal)

        val records = mockProducer.history()
        assertEquals(1, records.size)

        val sendRecord = records[0]
        assertNotNull(sendRecord.value())

        val headers = sendRecord.headers()
        assertNotNull(headers.lastHeader("notificationID").value())
        assertNotNull(headers.lastHeader("channel").value())
    }

    @Test
    fun testSendDealApproval_whenGivenInvalidMessage() {
        mockProducer.errorNext(RuntimeException("Kafka broker unavailable"))

        try {
            dealApprovalNotificationService.sendNotification(testLoanDeal)
        } catch (e: Exception) {
            Assertions.assertTrue(e is RuntimeException)
            assertEquals("Kafka broker unavailable", e.message)
        }
    }
}
