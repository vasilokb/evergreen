package aston.lab.loandealserver.configuration.kafka

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "spring.kafka.producer")
data class KafkaProducerProperties(
    var bootstrapServers: String,
    var acks: String,
    var topics: KafkaTopics,
    var properties: ProducerProperties
) {

    data class KafkaTopics(var dealStatusAgreed: String)

    data class ProducerProperties(
        val retries: Int,
        val idempotence: Boolean,
        val requestTimeout: Int
    )
}
