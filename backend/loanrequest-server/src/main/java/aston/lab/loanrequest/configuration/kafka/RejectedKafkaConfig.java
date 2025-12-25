package aston.lab.loanrequest.configuration.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.retrytopic.RetryTopicConfiguration;
import org.springframework.kafka.retrytopic.RetryTopicConfigurationBuilder;

@Configuration
public class RejectedKafkaConfig extends BaseKafkaConfig {

    @Value("${spring.kafka.producer.topics.request-status-rejected-topic-name}")
    private String rejectedTopicName;

    @Bean
    @Qualifier("statusRejectedProducerFactory")
    public ProducerFactory<String, Object> statusRejectedProducerFactory() {
        return producerFactory();
    }

    @Bean
    @Qualifier("statusRejectedRetryTopicConfiguration")
    public RetryTopicConfiguration statusRejectedRetryTopicConfiguration(
            @Qualifier("statusRejectedKafkaTemplate") KafkaTemplate<String, Object> kafkaTemplate) {
        return RetryTopicConfigurationBuilder.newInstance()
                .maxAttempts(3)
                .exponentialBackoff(1000, 2.0, 4000)
                .create(kafkaTemplate);
    }

    @Bean
    public NewTopic createRequestStatusRejectedTopic() {
        return TopicBuilder.name(rejectedTopicName)
                .partitions(topicPartitions)
                .replicas(topicReplicationFactor)
                .build();
    }

    @Bean
    @Qualifier("statusRejectedKafkaTemplate")
    KafkaTemplate<String, Object> statusRejectedKafkaTemplate(
            @Qualifier("statusRejectedProducerFactory")
                    ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
