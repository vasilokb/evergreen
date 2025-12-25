package aston.lab.limitserver.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.kafka")
public record KafkaProducerProperties(String bootstrapServers, Producer producer) {

    public record Producer(
            String serviceSource,
            Topics topics,
            String acks,
            boolean enableIdempotence,
            int linger,
            int retries,
            int requestTimeout) {}

    public record Topics(String limitStatusApproved, String expirationNotifications) {}
}
