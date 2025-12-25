package aston.lab.notificationsserver.config.kafka.properties

import aston.lab.notificationsserver.exception.ChannelNotFoundException
import aston.lab.notificationsserver.exception.MissingKafkaHeaderException
import aston.lab.notificationsserver.exception.ServiceSourceNotFoundException
import com.fasterxml.jackson.core.JsonParseException
import com.fasterxml.jackson.databind.JsonMappingException
import jakarta.validation.ConstraintViolationException
import java.time.format.DateTimeParseException
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.kafka.listener.DefaultErrorHandler
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "spring.kafka.retry")
class ExceptionRetryProperties {

    var initialInterval: Long = 500
    var multiplier: Double = 1.0
    var maxAttempts: Int = 2
    val notRetryableExceptions = listOf(
        IllegalArgumentException::class.java,
        JsonParseException::class.java,
        JsonMappingException::class.java,
        MissingKafkaHeaderException::class.java,
        DateTimeParseException::class.java,
        ServiceSourceNotFoundException::class.java,
        ChannelNotFoundException::class.java,
        ConstraintViolationException::class.java,
    )

    fun isNotRetryableException(e: Throwable?): Boolean {
        e ?: return false
        DefaultErrorHandler.defaultFatalExceptionsList()
        return notRetryableExceptions.any { it.isInstance(e) } ||
                DefaultErrorHandler.defaultFatalExceptionsList().any { it.isInstance(e) }
    }
}