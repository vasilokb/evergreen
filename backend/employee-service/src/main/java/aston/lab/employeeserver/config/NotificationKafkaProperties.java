package aston.lab.employeeserver.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "notification.kafka")
public class NotificationKafkaProperties {

    private String serviceSource;
    private Map<String, String> topics = new HashMap<>();

}
