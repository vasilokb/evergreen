package aston.lab.loanrequest.demo.it.service

import aston.lab.loanrequest.demo.configuration.kafka.Topic
import aston.lab.loanrequest.demo.configuration.kafka.properties.TopicProperties
import aston.lab.loanrequest.demo.configuration.retry.RetryConfig
import aston.lab.loanrequest.demo.data.constant.FormOwnership
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.integration.orchestrator.dto.ClientNotificationDto
import aston.lab.loanrequest.demo.it.AbstractIntegrationTest
import aston.lab.loanrequest.demo.util.DictionaryUtil
import com.fasterxml.jackson.databind.ObjectMapper
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.*
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import java.math.BigDecimal
import java.time.Duration
import java.time.OffsetDateTime
import java.util.*
import java.util.stream.Stream

class KafkaProducerServiceIT(
    private val loanRequestRepository: LoanRequestRepository,
    private val mapper: ObjectMapper,
    private val kafkaProperties: KafkaProperties,
    private val topicProperties: TopicProperties,
) : AbstractIntegrationTest() {

    private lateinit var orchestratorService: WireMockServer
    private var consumer: KafkaConsumer<String, Any>? = null

    companion object {
        private val CLIENT_ID: UUID = UUID.randomUUID()
        private val X_REQUEST_ID: UUID = UUID.randomUUID()
        private val DRAFT_STATUS: LoanStatus = DictionaryUtil.statusEntities[0]
        private val REJECTED_BY_BANK_STATUS: LoanStatus = DictionaryUtil.statusEntities[3]
        private val PRELIMINARY_APPROVED_STATUS: LoanStatus = DictionaryUtil.statusEntities[2]
        private val CLIENT_NOTIFICATION_DTO: ClientNotificationDto = ClientNotificationDto(
            clientId = CLIENT_ID,
            recipient = "email@mail.com",
            phoneNumber = "+79991236508"
        )

        @JvmStatic
        fun successTestData(): Stream<Arguments> = Stream.of(
            Arguments.of(Topic.REJECTED, REJECTED_BY_BANK_STATUS),
            Arguments.of(Topic.PRELIMINARY_APPROVED, PRELIMINARY_APPROVED_STATUS)
        )

        @JvmStatic
        fun errorTestData(): Stream<Arguments> = Stream.of(
            Arguments.of(REJECTED_BY_BANK_STATUS),
            Arguments.of(PRELIMINARY_APPROVED_STATUS)
        )
    }

    @BeforeEach
    fun setUp() {
        orchestratorService = WireMockServer(8070)
        orchestratorService.start()

        val config = kafkaProperties.buildConsumerProperties()
        config[ConsumerConfig.GROUP_ID_CONFIG] = "test-consumer-group"
        config[ConsumerConfig.AUTO_OFFSET_RESET_CONFIG] = "latest"
        consumer = KafkaConsumer<String, Any>(config)

        val topics = listOf(
            topicProperties.getTopic(Topic.REJECTED.description),
            topicProperties.getTopic(Topic.PRELIMINARY_APPROVED.description)
        )
        consumer?.subscribe(topics)

        loanRequestRepository.deleteAll()
        val loanRequestList = List(3) { createLoanRequest() }
        loanRequestRepository.saveAll(loanRequestList)
    }

    @AfterEach
    fun tearDown() {
        orchestratorService.stop()
        consumer?.close()
        loanRequestRepository.deleteAll()
    }

    private fun createLoanRequest(): LoanRequest = LoanRequest(
        requestId = null,
        mainRequestId = 12345L,
        createDate = OffsetDateTime.now(),
        amount = BigDecimal("100000"),
        termMonths = 12.toShort(),
        purpose = DictionaryUtil.purposeEntities[0],
        managerId = UUID.randomUUID(),
        closeDate = null,
        status = DRAFT_STATUS,
        pledge = DictionaryUtil.pledgeEntities[0],
        comment = null,
        clientId = CLIENT_ID,
        nameClient = "Ivan",
        formOwnership = FormOwnership.OOO,
        innClient = "1234567890",
        ogrnClient = "1234567890123",
        okvedClient = "62.01"
    )

    @Nested
    @DisplayName("Тесты для sendMessageIntoResponseStatusTopic")
    inner class SendMessageIntoResponseStatusTopic {

        @ParameterizedTest
        @MethodSource("aston.lab.loanrequest.demo.it.service.KafkaProducerServiceIT#successTestData")
        @DisplayName("Успешная отправка уведомления")
        fun sendMessage_success(topic: Topic, status: LoanStatus) {
            stubSuccessfulOrchestratorResponse()

            val loanRequestList = loanRequestRepository.findAll()
            updateLoanRequestsForKafka(loanRequestList, status)

            loanRequestRepository.saveAll(loanRequestList)
            val kafkaRecords = consumer?.poll(Duration.ofSeconds(40))

            assertThat(kafkaRecords).hasSize(2)
            orchestratorService.verify(
                2, postRequestedFor(
                    urlEqualTo("/api/v1.0/orchestrator/channel_notification")
                )
            )
        }

        @ParameterizedTest
        @MethodSource("aston.lab.loanrequest.demo.it.service.KafkaProducerServiceIT#errorTestData")
        @DisplayName("Ошибка от orchestrator")
        fun sendMessage_feignException(status: LoanStatus) {
            stubErrorOrchestratorResponse()

            val loanRequestList = loanRequestRepository.findAll()
            loanRequestList[0].status = status

            loanRequestRepository.save(loanRequestList[0])
            val kafkaRecords = consumer?.poll(Duration.ofSeconds(40))

            assertThat(kafkaRecords).hasSize(0)
            orchestratorService.verify(
                RetryConfig.MAX_ATTEMPTS,
                postRequestedFor(
                    urlEqualTo("/api/v1.0/orchestrator/channel_notification")
                )
            )
        }

        private fun stubSuccessfulOrchestratorResponse() {
            orchestratorService.stubFor(
                post(urlEqualTo("/api/v1.0/orchestrator/channel_notification"))
                    .withHeader("Content-Type", equalTo("application/json"))
                    .withHeader("X-Request-ID", matching(".*"))
                    .withRequestBody(equalToJson(mapper.writeValueAsString(listOf(CLIENT_ID))))
                    .willReturn(
                        aResponse().withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withHeader("X-Request-ID", X_REQUEST_ID.toString())
                            .withBody(mapper.writeValueAsString(listOf(CLIENT_NOTIFICATION_DTO)))
                    )
            )
        }

        private fun stubErrorOrchestratorResponse() {
            orchestratorService.stubFor(
                post(urlEqualTo("/api/v1.0/orchestrator/channel_notification"))
                    .withHeader("Content-Type", equalTo("application/json"))
                    .withHeader("X-Request-ID", matching(".*"))
                    .withRequestBody(equalToJson(mapper.writeValueAsString(listOf(CLIENT_ID))))
                    .willReturn(aResponse().withStatus(500))
            )
        }

        private fun updateLoanRequestsForKafka(loanRequestList: List<LoanRequest>, status: LoanStatus) {
            loanRequestList[0].status = status // Первый вызов кафки
            loanRequestList[1].status = status // Второй вызов кафки
            loanRequestList[2].amount = BigDecimal("1000000") // Статус не меняется - кафка не вызывается
        }
    }
}