package aston.lab.loandealserver.IT.kafka.producer

import aston.lab.loandealserver.IT.AbstractIT
import aston.lab.loandealserver.IT.annotation.IT
import aston.lab.loandealserver.configuration.constant.HeaderName
import aston.lab.loandealserver.data.constant.AgreementStatus
import aston.lab.loandealserver.data.constant.FormOwnership
import aston.lab.loandealserver.data.constant.Purpose
import aston.lab.loandealserver.data.constant.Status
import aston.lab.loandealserver.data.model.CurAcc
import aston.lab.loandealserver.data.model.DealLimit
import aston.lab.loandealserver.data.model.DealRequest
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.integration.kafka.dto.DealApprovalMessageDto
import aston.lab.loandealserver.integration.processing.dto.request.SubRequestIdDto
import aston.lab.loandealserver.integration.processing.dto.respose.ChannelNotificationDto
import aston.lab.loandealserver.service.DealApprovalNotificationService
import aston.lab.loandealserver.service.mapper.DealApprovalNotificationDtoMapper
import aston.lab.loanrequest.demo.configuration.retry.RetryConfig
import com.fasterxml.jackson.databind.ObjectMapper
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.equalToJson
import com.github.tomakehurst.wiremock.client.WireMock.matching
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo
import java.math.BigDecimal
import java.time.Duration
import java.time.OffsetDateTime
import java.util.*
import kotlin.test.assertEquals
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.common.serialization.StringDeserializer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.support.serializer.JsonDeserializer
import org.springframework.kafka.test.context.EmbeddedKafka

@IT
@EmbeddedKafka(
    partitions = 1,
    brokerProperties = ["listeners=PLAINTEXT://localhost:9092", "port=9092"]
)
class DealApprovalNotificationProducerServiceIT : AbstractIT() {

    @Autowired private lateinit var kafkaProducer: DealApprovalNotificationService

    @Autowired private lateinit var factory: DealApprovalNotificationDtoMapper

    @Autowired private lateinit var mapper: ObjectMapper

    private lateinit var consumer: KafkaConsumer<String, DealApprovalMessageDto>

    private lateinit var processingService: WireMockServer

    @Value("\${spring.kafka.producer.topics.deal-status-agreed}") private lateinit var topic: String

    private val orchestratorUrl = "/api/v1.0/orchestrator/client-contact-details"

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
            UUID.fromString("550e8400-e29b-41d4-a716-446655440012")
        )

    private val channelNotificationDto =
        ChannelNotificationDto(
            clientId = UUID.randomUUID(),
            recipient = "ivanov@example.com",
            phoneNumber = "912-514-18-17"
        )

    @BeforeEach
    fun setUp() {
        consumer =
            KafkaConsumer<String, DealApprovalMessageDto>(
                mapOf(
                    ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG to "localhost:9092",
                    ConsumerConfig.GROUP_ID_CONFIG to "test-group",
                    ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG to StringDeserializer::class.java,
                    ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG to JsonDeserializer::class.java,
                    ConsumerConfig.AUTO_OFFSET_RESET_CONFIG to "earliest",
                    JsonDeserializer.TRUSTED_PACKAGES to "*",
                    JsonDeserializer.VALUE_DEFAULT_TYPE to DealApprovalMessageDto::class.java
                )
            )

        consumer.subscribe(listOf(topic))
    }

    @AfterEach
    fun tearDown() {
        consumer.close()
    }

    @BeforeEach
    fun setUpWireMock() {
        processingService = WireMockServer(8070)
        processingService.start()
    }

    @AfterEach
    fun dropWireMock() {
        processingService.stop()
    }

    @Test
    fun `should send message to kafka`() {
        stubOrchestratorSuccessResponse(testLoanDeal)
        kafkaProducer.sendNotification(testLoanDeal)
        val records = consumer.poll(Duration.ofSeconds(5))
        assertEquals(1, records.count())
    }

    @Test
    fun `should send message with correct data`() {
        val expectedPayload = factory.toDto(testLoanDeal, channelNotificationDto)
        stubOrchestratorSuccessResponse(testLoanDeal)
        kafkaProducer.sendNotification(testLoanDeal)

        val records = consumer.poll(Duration.ofSeconds(5))
        assertEquals(1, records.count())

        val actualMessage = records.iterator().next().value()
        assertEquals(expectedPayload.value.body.dealId, actualMessage.body.dealId)
        assertEquals(expectedPayload.value.body.approvedRate, actualMessage.body.approvedRate)
        assertEquals(expectedPayload.value.body.creditNumber, actualMessage.body.creditNumber)
        assertEquals(expectedPayload.value.body.takenAmount, actualMessage.body.takenAmount)
        assertEquals(expectedPayload.value.body.nameClient, actualMessage.body.nameClient)

        processingService.verify(1, postRequestedFor(urlEqualTo(orchestratorUrl)))
    }

    @Test
    fun `should send message to correct topic`() {
        stubOrchestratorSuccessResponse(testLoanDeal)
        kafkaProducer.sendNotification(testLoanDeal)
        val records = consumer.poll(Duration.ofSeconds(5))
        val record = records.iterator().next()
        assertEquals(topic, record.topic())

        processingService.verify(1, postRequestedFor(urlEqualTo(orchestratorUrl)))
    }

    @Test
    fun `should handle multiple messages`() {
        val testLoanDeal2 =
            testLoanDeal.copy(dealId = UUID.randomUUID(), creditNumber = "EVG-0101-0001-002")
        stubOrchestratorSuccessResponse(testLoanDeal)
        stubOrchestratorSuccessResponse(testLoanDeal2)
        kafkaProducer.sendNotification(testLoanDeal)
        kafkaProducer.sendNotification(testLoanDeal2)

        val records = consumer.poll(Duration.ofSeconds(5))
        assertEquals(2, records.count())

        processingService.verify(2, postRequestedFor(urlEqualTo(orchestratorUrl)))
    }

    @Test
    fun `should send message with all required fields`() {
        stubOrchestratorSuccessResponse(testLoanDeal)
        kafkaProducer.sendNotification(testLoanDeal)
        val records = consumer.poll(Duration.ofSeconds(5))
        val message = records.iterator().next().value()

        Assertions.assertNotNull(message.body)
        Assertions.assertNotNull(message.channel)
        Assertions.assertNotNull(message.recipient)

        processingService.verify(1, postRequestedFor(urlEqualTo(orchestratorUrl)))
    }

    @Test
    fun `should retry when FeignClient Error`() {
        stubOrchestratorInternalServerErrorResponse(testLoanDeal)
        kafkaProducer.sendNotification(testLoanDeal)
        val records = consumer.poll(Duration.ofSeconds(5))
        assertEquals(0, records.count())
        processingService.verify(
            RetryConfig.MAX_ATTEMPTS,
            postRequestedFor(urlEqualTo(orchestratorUrl))
        )
    }

    private fun stubOrchestratorSuccessResponse(loanDeal: LoanDeal) {
        processingService.stubFor(
            post(urlEqualTo(orchestratorUrl))
                .withHeader(HeaderName.CONTENT_TYPE, equalTo("application/json"))
                .withHeader(HeaderName.X_REQUEST_ID, matching(".*"))
                .withRequestBody(
                    equalToJson(
                        mapper.writeValueAsString(
                            SubRequestIdDto(loanDeal.dealRequest!!.subRequestId)
                        )
                    )
                )
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader(HeaderName.CONTENT_TYPE, "application/json")
                        .withHeader(HeaderName.X_REQUEST_ID, UUID.randomUUID().toString())
                        .withBody(mapper.writeValueAsString(channelNotificationDto))
                )
        )
    }

    private fun stubOrchestratorInternalServerErrorResponse(loanDeal: LoanDeal) {
        processingService.stubFor(
            post(urlEqualTo(orchestratorUrl))
                .withHeader(HeaderName.CONTENT_TYPE, equalTo("application/json"))
                .withHeader(HeaderName.X_REQUEST_ID, matching(".*"))
                .withRequestBody(
                    equalToJson(
                        mapper.writeValueAsString(
                            SubRequestIdDto(loanDeal.dealRequest!!.subRequestId)
                        )
                    )
                )
                .willReturn(aResponse().withStatus(500))
        )
    }
}
