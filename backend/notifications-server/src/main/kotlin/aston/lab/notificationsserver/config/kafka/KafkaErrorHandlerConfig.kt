package aston.lab.notificationsserver.config.kafka

import aston.lab.notificationsserver.config.kafka.properties.ExceptionRetryProperties
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.common.TopicPartition
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.util.backoff.ExponentialBackOff

@Configuration
class KafkaErrorHandlerConfig(val exceptionRetryProperties: ExceptionRetryProperties) {

    @Bean
    fun deadLetterPublishingRecoverer(
        dlqKafkaTemplate: KafkaTemplate<String, String>
    ): DeadLetterPublishingRecoverer =
        DeadLetterPublishingRecoverer(dlqKafkaTemplate) { record, _ ->
            TopicPartition(record.topic() + ".dlq", record.partition())
        }

    @Bean
    fun errorHandler(
        deadLetterPublishingRecoverer: DeadLetterPublishingRecoverer
    ): DefaultErrorHandler {
        val backOff = ExponentialBackOff().apply {
            initialInterval = exceptionRetryProperties.initialInterval
            multiplier = exceptionRetryProperties.multiplier
            maxAttempts = exceptionRetryProperties.maxAttempts
        }

        return DefaultErrorHandler(deadLetterPublishingRecoverer, backOff).apply {
            addNotRetryableExceptions(
                *exceptionRetryProperties.notRetryableExceptions.toTypedArray()
            )
            setRetryListeners({ _: ConsumerRecord<*, *>?, ex: Exception, deliveryAttempt: Int ->
                val exception = ex.cause
                if (exceptionRetryProperties.isNotRetryableException(exception)) {
                    log.error("Ошибка обработки сообщения без повторной попытки:", exception)
                } else {
                    log.info("Попытка обработки ${deliveryAttempt}/${exceptionRetryProperties.maxAttempts + 1}. Ошибка: ${ex::class.java.simpleName} - ${ex.message}")
                    if (deliveryAttempt == 1) {
                        log.error("Полная ошибка обработки сообщения:", exception)
                    }
                    if (deliveryAttempt >= exceptionRetryProperties.maxAttempts + 1) {
                        log.warn("Превышено максимальное количество попыток (${exceptionRetryProperties.maxAttempts + 1}). Исходная ошибка: ${ex::class.java.simpleName} - ${ex.message}")
                    }
                }
            })
        }
    }

    companion object {
        private val log = LoggerFactory.getLogger(KafkaErrorHandlerConfig::class.java)
    }
}
