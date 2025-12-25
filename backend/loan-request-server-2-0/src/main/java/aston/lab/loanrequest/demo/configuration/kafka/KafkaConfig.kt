package aston.lab.loanrequest.demo.configuration.kafka

import aston.lab.loanrequest.demo.configuration.kafka.properties.TopicProperties
import org.apache.kafka.clients.admin.NewTopic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.TopicBuilder
import org.springframework.kafka.core.DefaultKafkaProducerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.core.ProducerFactory

@Configuration
@EnableConfigurationProperties(KafkaProperties::class)
class KafkaConfig {

    @Autowired
    private lateinit var kafkaProperties: KafkaProperties

    @Autowired
    protected lateinit var topicProperties: TopicProperties

    @Bean
    fun producerFactory(): ProducerFactory<String, Any> {
        val configProps = kafkaProperties.buildProducerProperties()
        return DefaultKafkaProducerFactory(configProps)
    }

    @Bean
    fun kafkaTemplate(): KafkaTemplate<String, Any> {
        return KafkaTemplate(producerFactory())
    }

    @Bean
    @Qualifier("createResponseStatusRejectedTopic")
    fun createResponseStatusRejectedTopic(): NewTopic {
        return TopicBuilder.name(topicProperties.getTopic(Topic.REJECTED.description))
            .partitions(topicProperties.partitions)
            .replicas(topicProperties.replicationFactor)
            .build()
    }

    @Bean
    @Qualifier("createResponseStatusPreliminaryApprovedTopic")
    fun createResponseStatusPreliminaryApprovedTopic(): NewTopic {
        return TopicBuilder.name(topicProperties.getTopic(Topic.PRELIMINARY_APPROVED.description))
            .partitions(topicProperties.partitions)
            .replicas(topicProperties.replicationFactor)
            .build()
    }

    @ConditionalOnProperty(
        prefix = "app.kafka-outbox",
        name = ["enabled"],
        havingValue = "true",
        matchIfMissing = false
    )
    @Bean
    fun producerFactoryString(): ProducerFactory<String, String> {
        val configProps = kafkaProperties.buildProducerProperties()
        return DefaultKafkaProducerFactory(configProps)
    }

    @ConditionalOnProperty(
        prefix = "app.kafka-outbox",
        name = ["enabled"],
        havingValue = "true",
        matchIfMissing = false
    )
    @Bean
    fun kafkaTemplateString(): KafkaTemplate<String, String> {
        return KafkaTemplate(producerFactoryString())
    }
}