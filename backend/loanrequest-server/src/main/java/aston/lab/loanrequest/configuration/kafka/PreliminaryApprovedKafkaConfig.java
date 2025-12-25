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
public class PreliminaryApprovedKafkaConfig extends BaseKafkaConfig {

    @Value("${spring.kafka.producer.topics.limit-status-preliminary-approved}")
    private String preliminaryApprovedTopicName;

    @Bean
    @Qualifier("statusPreliminaryApprovedProducerFactory")
    public ProducerFactory<String, Object> statusPreliminaryApprovedProducerFactory() {
        return producerFactory();
    }

    @Bean
    @Qualifier("statusPreliminaryApprovedRetryTopicConfiguration")
    public RetryTopicConfiguration statusPreliminaryApprovedRetryTopicConfiguration(
            @Qualifier("statusPreliminaryApprovedKafkaTemplate")
                    KafkaTemplate<String, Object> kafkaTemplate) {
        return RetryTopicConfigurationBuilder.newInstance()
                .maxAttempts(3)
                .exponentialBackoff(1000, 2.0, 4000)
                .create(kafkaTemplate);
    }

    @Bean
    public NewTopic createLimitStatusPreliminaryApprovedTopic() {
        return TopicBuilder.name(preliminaryApprovedTopicName)
                .partitions(topicPartitions)
                .replicas(topicReplicationFactor)
                .build();
    }

    @Bean
    @Qualifier("statusPreliminaryApprovedKafkaTemplate")
    KafkaTemplate<String, Object> statusPreliminaryApprovedKafkaTemplate(
            @Qualifier("statusPreliminaryApprovedProducerFactory")
                    ProducerFactory<String, Object> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }
}
