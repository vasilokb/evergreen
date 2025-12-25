package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.configuration.kafka.Topic
import aston.lab.loanrequest.demo.configuration.kafka.properties.TopicProperties
import aston.lab.loanrequest.demo.integration.kafka.message.structure.KafkaBody
import aston.lab.loanrequest.demo.integration.kafka.message.structure.Value
import aston.lab.loanrequest.demo.integration.kafka.service.impl.KafkaProducerServiceImpl
import aston.lab.loanrequest.demo.integration.kafka.service.mapper.ClientNotificationDtoToValue
import aston.lab.loanrequest.demo.integration.orchestrator.dto.ClientNotificationDto
import aston.lab.loanrequest.demo.integration.orchestrator.service.OrchestratorService
import feign.FeignException
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.SendResult
import org.springframework.messaging.Message
import java.util.*
import java.util.concurrent.CompletableFuture

@ExtendWith(MockitoExtension::class)
class KafkaProducerServiceImplTest {

    @Mock
    private lateinit var kafkaTemplate: KafkaTemplate<String, Any>

    @Mock
    private lateinit var orchestratorService: OrchestratorService

    @Mock
    private lateinit var clientNotificationDtoToValue: ClientNotificationDtoToValue

    @Mock
    private lateinit var topicProperties: TopicProperties

    @InjectMocks
    private lateinit var kafkaProducerService: KafkaProducerServiceImpl

    private val clientId = UUID.randomUUID()

    @Nested
    @DisplayName("Тесты для метода sendMessageIntoResponseStatusRejectedTopic")
    inner class SendMessageIntoResponseStatusRejectedTopic {

        private val notificationChannels = ClientNotificationDto(
            clientId = clientId,
            recipient = "email@mail.com",
            phoneNumber = "1234567890",
        )

        private val body: KafkaBody = KafkaBody(
            requestId = UUID.randomUUID(),
            mainRequestId = 12345L,
            nameClient = "Ivan",
            status = "Отказ по инициативе банка"
        )

        private val value: Value = Value(
            channel = "email",
            recipient = "email@mail.com",
            phoneNumber = "1234567890",
            body = body,
        )

        @ParameterizedTest
        @EnumSource(value = Topic::class, names = ["REJECTED", "PRELIMINARY_APPROVED"])
        @DisplayName("Успешное формирование и начало отправки сообщения")
        fun sendMessage_success(topic: Topic) {
            val kafkaResponse = CompletableFuture<SendResult<String, Any>>().apply {
                complete(null)
            }
            Mockito
                .`when`(orchestratorService.getClientNotificationChannels(any(), any()))
                .thenReturn(listOf(notificationChannels))
            Mockito
                .`when`(clientNotificationDtoToValue.toValue(notificationChannels, body))
                .thenReturn(value)
            Mockito.`when`(topicProperties.getTopic(any())).thenReturn("topic")
            Mockito.`when`(kafkaTemplate.send(any<Message<Any>>())).thenReturn(kafkaResponse)
            kafkaProducerService.sendMessageIntoResponseStatusTopic(body, clientId, topic)
            verify(kafkaTemplate).send(any<Message<Any>>())
        }

        @ParameterizedTest
        @EnumSource(value = Topic::class, names = ["REJECTED", "PRELIMINARY_APPROVED"])
        @DisplayName("Ошибка при отправке сообщения")
        fun sendMessage_kafkaFailed(topic: Topic) {
            val kafkaResponse = CompletableFuture<SendResult<String, Any>>().apply {
                completeExceptionally(Exception("Ошибка при отправке сообщения"))
            }
            Mockito
                .`when`(orchestratorService.getClientNotificationChannels(any(), any()))
                .thenReturn(listOf(notificationChannels))
            Mockito
                .`when`(clientNotificationDtoToValue.toValue(notificationChannels, body))
                .thenReturn(value)
            Mockito.`when`(topicProperties.getTopic(any())).thenReturn("topic")
            Mockito.`when`(kafkaTemplate.send(any<Message<Any>>())).thenReturn(kafkaResponse)
            kafkaProducerService.sendMessageIntoResponseStatusTopic(body, clientId, topic)
            verify(kafkaTemplate).send(any<Message<Any>>())
        }

        @ParameterizedTest
        @EnumSource(value = Topic::class, names = ["REJECTED", "PRELIMINARY_APPROVED"])
        @DisplayName("Нет доступа к orchestrator FeignException")
        fun sendMessage_orchestratorFeignException(topic: Topic) {
            Mockito.`when`(topicProperties.getTopic(any())).thenReturn("topic")
            Mockito
                .`when`(orchestratorService.getClientNotificationChannels(any(), any()))
                .thenThrow(FeignException::class.java)
            assertThrows<FeignException> {
                kafkaProducerService.sendMessageIntoResponseStatusTopic(
                    body,
                    clientId,
                    topic
                )
            }
            verify(kafkaTemplate, never()).send(any<Message<Any>>())
        }
    }
}