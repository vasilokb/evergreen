package aston.lab.loanrequest.demo.integration.kafka.outbox.configuration

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "app.kafka-outbox")
class OutboxProperties {
    var enabled: Boolean = false
    var initialDelayMs: Int = 20000
    var delayMs: Int = 10000
    var eventsPerWork: Int = 100
}