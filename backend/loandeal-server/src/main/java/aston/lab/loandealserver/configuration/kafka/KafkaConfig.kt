package aston.lab.loandealserver.configuration.kafka

import aston.lab.loandealserver.integration.kafka.dto.DealApprovalMessageDto
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.common.serialization.StringSerializer
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.DefaultKafkaProducerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.core.ProducerFactory
import org.springframework.kafka.support.serializer.JsonSerializer

@Configuration
@EnableConfigurationProperties(KafkaProducerProperties::class)
class KafkaConfig(private val kafkaProperties: KafkaProducerProperties) {

    @Bean
    fun dealApprovalMessageProducerFactory(): ProducerFactory<String, DealApprovalMessageDto> {
        val props =
            mapOf(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG to kafkaProperties.bootstrapServers,
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG to StringSerializer::class.java,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG to JsonSerializer::class.java,
                ProducerConfig.ACKS_CONFIG to kafkaProperties.acks,
                ProducerConfig.RETRIES_CONFIG to kafkaProperties.properties.retries,
                ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG to kafkaProperties.properties.idempotence,
                ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG to
                    kafkaProperties.properties.requestTimeout,
                JsonSerializer.ADD_TYPE_INFO_HEADERS to false
            )

        return DefaultKafkaProducerFactory(props)
    }

    @Bean
    fun dealApprovalMessageKafkaTemplate(): KafkaTemplate<String, DealApprovalMessageDto> {
        return KafkaTemplate(dealApprovalMessageProducerFactory()).apply {
            defaultTopic = kafkaProperties.topics.dealStatusAgreed
        }
    }
}
