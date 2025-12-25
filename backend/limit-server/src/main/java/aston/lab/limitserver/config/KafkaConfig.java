package aston.lab.limitserver.config;

import aston.lab.limitserver.dto.LoanRequestApprovedStatusResponseDto;
import aston.lab.limitserver.integration.kafka.dto.ExpirationNotificationDto;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(KafkaProducerProperties.class)
public class KafkaConfig {

    private final KafkaProducerProperties properties;

    private <K, V> void putIfNotNull(Map<K, V> map, K key, V value) {
        if (value != null) {
            map.put(key, value);
        }
    }

    @Bean
    public Map<String, Object> producerConfig() {

        Map<String, Object> config = new HashMap<>();
        putIfNotNull(
                config, ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, properties.bootstrapServers());
        putIfNotNull(config, ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        putIfNotNull(config, ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        putIfNotNull(config, ProducerConfig.ACKS_CONFIG, properties.producer().acks());
        putIfNotNull(
                config, ProducerConfig.LINGER_MS_CONFIG, properties.producer().linger());
        putIfNotNull(
                config,
                ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG,
                properties.producer().requestTimeout());
        putIfNotNull(
                config,
                ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG,
                properties.producer().enableIdempotence());
        putIfNotNull(
                config, ProducerConfig.RETRIES_CONFIG, properties.producer().retries());
        return config;
    }

    @Bean
    public ProducerFactory<String, LoanRequestApprovedStatusResponseDto>
            loanRequestApprovedStatusProducerFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfig());
    }

    @Bean
    public ProducerFactory<String, ExpirationNotificationDto>
            expirationNotificationProducerFactory() {
        return new DefaultKafkaProducerFactory<>(producerConfig());
    }

    @Bean
    public KafkaTemplate<String, LoanRequestApprovedStatusResponseDto>
            loanRequestApprovedStatusKafkaTemplate() {
        KafkaTemplate<String, LoanRequestApprovedStatusResponseDto> kafkaTemplate =
                new KafkaTemplate<>(loanRequestApprovedStatusProducerFactory());
        kafkaTemplate.setDefaultTopic(properties.producer().topics().limitStatusApproved());
        return kafkaTemplate;
    }

    @Bean
    public KafkaTemplate<String, ExpirationNotificationDto> expirationNotificationKafkaTemplate() {
        KafkaTemplate<String, ExpirationNotificationDto> kafkaTemplate =
                new KafkaTemplate<>(expirationNotificationProducerFactory());
        kafkaTemplate.setDefaultTopic(properties.producer().topics().expirationNotifications());
        return kafkaTemplate;
    }
}
