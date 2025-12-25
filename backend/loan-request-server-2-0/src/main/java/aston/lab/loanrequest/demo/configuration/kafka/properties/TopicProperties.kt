package aston.lab.loanrequest.demo.configuration.kafka.properties

import aston.lab.loanrequest.demo.exception.KafkaTopicNotExistException
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "spring.kafka.topic-properties")
class TopicProperties {

    var topics: Map<String, String> = mapOf()
    var partitions: Int = 1
    var replicationFactor: Int = 1

    fun getTopic(key: String): String {
        return topics[key] ?: throw KafkaTopicNotExistException("Kafka topic $key does not exist")
    }
}
