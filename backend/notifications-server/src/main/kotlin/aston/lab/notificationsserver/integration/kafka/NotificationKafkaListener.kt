package aston.lab.notificationsserver.integration.kafka

import aston.lab.notificationsserver.config.kafka.KafkaErrorHandlerConfig
import aston.lab.notificationsserver.integration.kafka.payload.MessagePayload
import aston.lab.notificationsserver.integration.kafka.payload.body.ClientWelcomeNotificationBody
import aston.lab.notificationsserver.integration.kafka.payload.body.UserPasswordUpdateByAdminNotification
import aston.lab.notificationsserver.integration.kafka.payload.body.UserWelcomeNotificationBody
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.kotlinModule
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component

@Component
class NotificationKafkaListener {

    private val objectMapper: ObjectMapper = ObjectMapper().registerModule(kotlinModule())

    @KafkaListener(topics = ["infoClient"])
    fun listenToClientRegistration(@Payload message: String, @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String) {
        log.info("Received $message from $topic")

        val payload: MessagePayload<ClientWelcomeNotificationBody> = parsePayload(message)

        //TODO: обработка регистрации клиента
    }

    @KafkaListener(topics = ["userRegistrationSuccess"])
    fun listenToUserRegistration(@Payload message: String, @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String) {
        log.info("Received $message from $topic")

        val payload: MessagePayload<UserWelcomeNotificationBody> = parsePayload(message)

        //TODO: обработка регистрации пользователя
    }

    @KafkaListener(topics = ["passwordUpdateByAdmin"])
    fun listenToPasswordUpdateByAdmin(@Payload message: String, @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String) {
        log.info("Received $message from $topic")

        val payload: MessagePayload<UserPasswordUpdateByAdminNotification> = parsePayload(message)

        //TODO: обработка регистрации пользователя
    }

    private inline fun <reified T : Any> parsePayload(message: String): MessagePayload<T> {
        val typeRef = object : TypeReference<MessagePayload<T>>() {}
        return objectMapper.readValue(message, typeRef)
    }

    companion object {
        private val log = LoggerFactory.getLogger(KafkaErrorHandlerConfig::class.java)
    }
}
