package aston.lab.currentaccount.integration.kafka.producer.outbox.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@ConfigurationProperties(prefix = "app.kafka-outbox")
@Getter
@Setter
@Configuration
public class OutboxProperties {
    private int initialDelayMs = 20000;
    private int delayMs = 10000;
    private int eventsPerWork = 100;
}
