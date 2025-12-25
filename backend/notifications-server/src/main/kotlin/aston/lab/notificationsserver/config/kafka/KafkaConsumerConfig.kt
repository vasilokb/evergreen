package aston.lab.notificationsserver.config.kafka

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.kafka.KafkaProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import
import org.springframework.kafka.annotation.EnableKafka
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory
import org.springframework.kafka.core.ConsumerFactory
import org.springframework.kafka.core.DefaultKafkaConsumerFactory
import org.springframework.kafka.listener.ContainerProperties
import org.springframework.kafka.listener.DefaultErrorHandler

@Configuration
@EnableKafka
@EnableConfigurationProperties(KafkaProperties::class)
@Import(KafkaDlqProducerConfig::class, KafkaErrorHandlerConfig::class)
class KafkaConsumerConfig() {

    @Autowired
    private lateinit var kafkaProperties: KafkaProperties

    @Bean
    fun consumerFactory(): ConsumerFactory<String, String> =
        DefaultKafkaConsumerFactory(kafkaProperties.buildConsumerProperties())

    @Bean
    fun kafkaListenerContainerFactory(
        errorHandler: DefaultErrorHandler
    ): ConcurrentKafkaListenerContainerFactory<String, String> =
        ConcurrentKafkaListenerContainerFactory<String, String>().apply {
            consumerFactory = consumerFactory()
            containerProperties.ackMode = ContainerProperties.AckMode.RECORD
            setCommonErrorHandler(errorHandler)
        }
}
