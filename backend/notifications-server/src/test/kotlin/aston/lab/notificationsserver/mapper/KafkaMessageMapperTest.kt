package aston.lab.notificationsserver.mapper

import aston.lab.notificationsserver.config.constant.CustomKafkaHeaders
import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import aston.lab.notificationsserver.exception.ServiceSourceNotFoundException
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import aston.lab.notificationsserver.integration.kafka.dto.body.LoanRequestStatusChangedBody
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.exc.ValueInstantiationException
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import jakarta.validation.ConstraintViolationException
import jakarta.validation.Validation
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeParseException
import java.util.*
import kotlin.test.assertEquals
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows


class KafkaMessageMapperTest {

    private val mapper = ObjectMapper().registerKotlinModule()

    private val validator = Validation.buildDefaultValidatorFactory().validator

    private val kafkaMessageMapper: KafkaMessageMapper = KafkaMessageMapper(mapper, validator)

    data class TestKafkaMessageDto(
        val key: String? = null,
        val headers: Headers,
        val value: Value,
    ) {
        data class Headers(
            val notificationId: String,
            val createTimestamp: String,
            val serviceSource: String,
        )

        data class Value(
            val channel: String,
            val recipient: String,
            val phoneNumber: String,
            val body: LoanRequestStatusChangedBody,
        )
    }

    private fun createConsumerRecord(message: TestKafkaMessageDto): ConsumerRecord<String, String> {
        val value = mapper.writeValueAsString(message.value)
        val record = ConsumerRecord("topic", 1, 1L, "", value)
        record.headers().add(CustomKafkaHeaders.NOTIFICATION_ID, message.headers.notificationId.toByteArray())
        record.headers().add(CustomKafkaHeaders.CREATE_TIMESTAMP, message.headers.createTimestamp.toByteArray())
        record.headers().add(CustomKafkaHeaders.SERVICE_SOURCE, message.headers.serviceSource.toByteArray())
        return record
    }

    @DisplayName("Успешный сценарий - валидные данные")
    @Test
    fun success_mapping() {
        val testDto = TestKafkaMessageDto(
            headers = TestKafkaMessageDto.Headers(
                notificationId = UUID.randomUUID().toString(),
                createTimestamp = Instant.now().toString(),
                serviceSource = ServiceSource.LOAN_REQUEST.description
            ), value = TestKafkaMessageDto.Value(
                channel = Channel.EMAIL.description,
                recipient = "mail@example.com",
                phoneNumber = "+44444",
                body = LoanRequestStatusChangedBody(
                    requestId = UUID.randomUUID(),
                    mainRequestId = "123432",
                    nameClient = "Test client name",
                    status = "Test status",
                )
            )
        )
        val record = createConsumerRecord(testDto)
        val result = kafkaMessageMapper.toDto(record,
            object : TypeReference<KafkaMessageDto.Value<LoanRequestStatusChangedBody>>() {})
        assertEquals(result.headers.notificationId, UUID.fromString(testDto.headers.notificationId))
        assertEquals(
            result.headers.createTimestamp.atOffset(ZoneOffset.UTC).toString(), testDto.headers.createTimestamp
        )
        assertEquals(result.headers.serviceSource.description, testDto.headers.serviceSource)
        assertEquals(result.value.channel.description, testDto.value.channel)
        assertEquals(result.value.recipient, testDto.value.recipient)
        assertEquals(result.value.phoneNumber, testDto.value.phoneNumber)
        assertEquals(result.value.body.requestId, testDto.value.body.requestId)
        assertEquals(result.value.body.status, testDto.value.body.status)
        assertEquals(result.value.body.nameClient, testDto.value.body.nameClient)
        assertEquals(result.value.body.status, testDto.value.body.status)
    }

    @DisplayName("Невалидный сервис-источник")
    @Test
    fun failure_serviceSourceException() {
        val testDto = TestKafkaMessageDto(
            headers = TestKafkaMessageDto.Headers(
                notificationId = UUID.randomUUID().toString(),
                createTimestamp = Instant.now().toString(),
                serviceSource = "Invalid"
            ), value = TestKafkaMessageDto.Value(
                channel = Channel.EMAIL.description,
                recipient = "mail@example.com",
                phoneNumber = "+44444",
                body = LoanRequestStatusChangedBody(
                    requestId = UUID.randomUUID(),
                    mainRequestId = "123432",
                    nameClient = "Test client name",
                    status = "Test status",
                )
            )
        )
        val record = createConsumerRecord(testDto)
        assertThrows<ServiceSourceNotFoundException> {
            kafkaMessageMapper.toDto(record,
                object : TypeReference<KafkaMessageDto.Value<LoanRequestStatusChangedBody>>() {})
        }
    }

    @DisplayName("Невалидный notificationId")
    @Test
    fun failure_invalidNotificationId() {
        val testDto = TestKafkaMessageDto(
            headers = TestKafkaMessageDto.Headers(
                notificationId = "Invalid",
                createTimestamp = Instant.now().toString(),
                serviceSource = ServiceSource.LOAN_REQUEST.description
            ), value = TestKafkaMessageDto.Value(
                channel = Channel.EMAIL.description,
                recipient = "mail@example.com",
                phoneNumber = "+44444",
                body = LoanRequestStatusChangedBody(
                    requestId = UUID.randomUUID(),
                    mainRequestId = "123432",
                    nameClient = "Test client name",
                    status = "Test status",
                )
            )
        )
        val record = createConsumerRecord(testDto)
        assertThrows<IllegalArgumentException> {
            kafkaMessageMapper.toDto(record,
                object : TypeReference<KafkaMessageDto.Value<LoanRequestStatusChangedBody>>() {})
        }
    }

    @DisplayName("Невалидная дата-время")
    @Test
    fun failure_dateTimeParseException() {
        val testDto = TestKafkaMessageDto(
            headers = TestKafkaMessageDto.Headers(
                notificationId = UUID.randomUUID().toString(),
                createTimestamp = "Invalid",
                serviceSource = ServiceSource.LOAN_REQUEST.description
            ), value = TestKafkaMessageDto.Value(
                channel = Channel.EMAIL.description,
                recipient = "mail@example.com",
                phoneNumber = "+44444",
                body = LoanRequestStatusChangedBody(
                    requestId = UUID.randomUUID(),
                    mainRequestId = "123432",
                    nameClient = "Test client name",
                    status = "Test status",
                )
            )
        )
        val record = createConsumerRecord(testDto)
        assertThrows<DateTimeParseException> {
            kafkaMessageMapper.toDto(record,
                object : TypeReference<KafkaMessageDto.Value<LoanRequestStatusChangedBody>>() {})
        }
    }

    @DisplayName("Невалидная канал уведомления")
    @Test
    fun failure_channelException() {
        val testDto = TestKafkaMessageDto(
            headers = TestKafkaMessageDto.Headers(
                notificationId = UUID.randomUUID().toString(),
                createTimestamp = Instant.now().toString(),
                serviceSource = ServiceSource.LOAN_REQUEST.description
            ), value = TestKafkaMessageDto.Value(
                channel = "Invalid",
                recipient = "mail@example.com",
                phoneNumber = "+44444",
                body = LoanRequestStatusChangedBody(
                    requestId = UUID.randomUUID(),
                    mainRequestId = "123432",
                    nameClient = "Test client name",
                    status = "Test status",
                )
            )
        )
        val record = createConsumerRecord(testDto)
        assertThrows<ValueInstantiationException> {
            kafkaMessageMapper.toDto(record,
                object : TypeReference<KafkaMessageDto.Value<LoanRequestStatusChangedBody>>() {})
        }
    }

    @DisplayName("Невалидная почта")
    @Test
    fun failure_emailValidationException() {
        val testDto = TestKafkaMessageDto(
            headers = TestKafkaMessageDto.Headers(
                notificationId = UUID.randomUUID().toString(),
                createTimestamp = Instant.now().toString(),
                serviceSource = ServiceSource.LOAN_REQUEST.description
            ), value = TestKafkaMessageDto.Value(
                channel = Channel.EMAIL.description,
                recipient = "invalid",
                phoneNumber = "+44444",
                body = LoanRequestStatusChangedBody(
                    requestId = UUID.randomUUID(),
                    mainRequestId = "123432",
                    nameClient = "Test client name",
                    status = "Test status",
                )
            )
        )
        val record = createConsumerRecord(testDto)
        assertThrows<ConstraintViolationException> {
            kafkaMessageMapper.toDto(record,
                object : TypeReference<KafkaMessageDto.Value<LoanRequestStatusChangedBody>>() {})
        }
    }

    @DisplayName("Невалидный номер телефона")
    @Test
    fun failure_phoneNumberException() {
        val testDto = TestKafkaMessageDto(
            headers = TestKafkaMessageDto.Headers(
                notificationId = UUID.randomUUID().toString(),
                createTimestamp = Instant.now().toString(),
                serviceSource = ServiceSource.LOAN_REQUEST.description
            ), value = TestKafkaMessageDto.Value(
                channel = Channel.EMAIL.description,
                recipient = "mail@example.com",
                phoneNumber = "invalid",
                body = LoanRequestStatusChangedBody(
                    requestId = UUID.randomUUID(),
                    mainRequestId = "123432",
                    nameClient = "Test client name",
                    status = "Test status",
                )
            )
        )
        val record = createConsumerRecord(testDto)
        assertThrows<ConstraintViolationException> {
            kafkaMessageMapper.toDto(record,
                object : TypeReference<KafkaMessageDto.Value<LoanRequestStatusChangedBody>>() {})
        }
    }
}