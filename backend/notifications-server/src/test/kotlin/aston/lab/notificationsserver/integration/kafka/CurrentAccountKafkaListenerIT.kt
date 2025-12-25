package aston.lab.notificationsserver.integration.kafka

import aston.lab.notificationsserver.config.constant.CustomKafkaHeaders
import aston.lab.notificationsserver.data.model.Template
import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import aston.lab.notificationsserver.data.model.enums.Status
import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.data.repository.NotificationsRepository
import aston.lab.notificationsserver.data.repository.TemplateRepository
import aston.lab.notificationsserver.integration.AbstractIntegrationTest
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import aston.lab.notificationsserver.integration.kafka.util.KafkaProducerUtil
import com.fasterxml.jackson.databind.ObjectMapper
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.util.*
import java.util.concurrent.TimeUnit
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerConfig
import org.assertj.core.api.Assertions.assertThat
import org.awaitility.Awaitility.await
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties


@EnableConfigurationProperties(KafkaProperties::class)
class CurrentAccountKafkaListenerIT(
    private val kafkaProperties: KafkaProperties,
    private val templateRepository: TemplateRepository,
    private val notificationsRepository: NotificationsRepository,
    private val mapper: ObjectMapper,
) : AbstractIntegrationTest() {

    private lateinit var producer: KafkaProducer<String, String>

    @Value("\${spring.kafka.topic.current-account.blocked-status}")
    private val blockedStatusTopic: String? = null

    @BeforeEach
    fun addTemplate() {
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
    }

    @BeforeEach
    fun setProducer() {
        val config = kafkaProperties.buildProducerProperties()
        println("Producer config: $config")
        println("Value serializer: ${config[ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG]}")
        producer = KafkaProducer(config)
    }

    @AfterEach
    fun reset() {
        producer.close()
        notificationsRepository.deleteAll()
        templateRepository.deleteAll()
    }


    @Nested
    @DisplayName("Тесты consumer по изменению статуса CurrentAccount")
    inner class ConsumeCurrentAccount {

        private val dto = KafkaMessageDto(
            key = null,
            headers = KafkaMessageDto.Headers(
                notificationId = UUID.randomUUID(),
                createTimestamp = LocalDateTime.now(),
                serviceSource = ServiceSource.CURRENT_ACCOUNT
            ),
            value = KafkaMessageDto.Value(
                channel = Channel.EMAIL,
                recipient = "ivanov22@mail.com",
                phoneNumber = "+73536402326",
                body = mapOf(
                    "curAccId" to "123e4567-e89b-12d3-a456-426655440099",
                    "accountNumber" to "12345678901234567890",
                    "openDate" to "2024-01-01T00:00:00Z",
                    "typeAccount" to "payment",
                    "statusAccount" to "blocked"
                )
            )
        )


        @Test
        @DisplayName("Успешно чтение и сохранение в БД")
        fun consumeLoanRequest_success() {
            val message = KafkaProducerUtil.createMessage(isValid = true, blockedStatusTopic!!, dto)
            producer.send(message)
            await().atMost(10, TimeUnit.SECONDS).pollInterval(1, TimeUnit.SECONDS).untilAsserted {
                val notifications = notificationsRepository.findAll()
                assertThat(notifications).hasSize(1)
                val savedNotification = notifications.last()
                assertThat(savedNotification.recipient).isEqualTo(dto.value.recipient)
                assertThat(savedNotification.channel).isEqualTo(dto.value.channel)
                assertThat(savedNotification.serviceSource).isEqualTo(dto.headers.serviceSource)
                assertThat(savedNotification.template.templateName).isEqualTo(TemplateName.CURRENT_ACCOUNT_STATUS_CHANGED)
                assertThat(savedNotification.status).isEqualTo(Status.PENDING)
                assertThat(savedNotification.createTime.truncatedTo(ChronoUnit.MILLIS)).isEqualTo(dto.headers.createTimestamp.truncatedTo(ChronoUnit.MILLIS))
            }
        }

        @Test
        @DisplayName("Ошибка обработки сообщения - отправка в DLQ")
        fun consumeLoanRequest_failed() {
            val consumer = KafkaConsumer<String, String>(kafkaProperties.buildConsumerProperties())
            consumer.subscribe(listOf("$blockedStatusTopic.dlq"))
            val message = KafkaProducerUtil.createMessage(isValid = false, blockedStatusTopic!!, dto)
            producer.send(message)
            val kafkaRecords = consumer.poll(Duration.ofSeconds(10))
            val notifications = notificationsRepository.findAll()
            assertThat(notifications).hasSize(0)
            assertThat(kafkaRecords.count()).isEqualTo(1)
            assertThat(
                kafkaRecords.last().headers().lastHeader(CustomKafkaHeaders.SERVICE_SOURCE)
            ).isEqualTo(message.headers().lastHeader(CustomKafkaHeaders.SERVICE_SOURCE))
            consumer.close()
        }
    }
}