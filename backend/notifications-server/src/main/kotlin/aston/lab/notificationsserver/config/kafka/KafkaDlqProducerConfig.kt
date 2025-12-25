package aston.lab.notificationsserver.config.kafka

import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.core.DefaultKafkaProducerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.core.ProducerFactory

@Configuration
@EnableConfigurationProperties(KafkaProperties::class)
class KafkaDlqProducerConfig(
    private val kafkaProperties: KafkaProperties
) {

    @Bean
    fun dlqProducerFactory(): ProducerFactory<String, String> =
        DefaultKafkaProducerFactory(kafkaProperties.buildProducerProperties())


    @Bean
    fun dlqKafkaTemplate(): KafkaTemplate<String, String> =
        KafkaTemplate(dlqProducerFactory())
}
