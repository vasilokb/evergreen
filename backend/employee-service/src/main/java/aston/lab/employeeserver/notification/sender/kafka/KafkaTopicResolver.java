package aston.lab.employeeserver.notification.sender.kafka;

import aston.lab.employeeserver.config.NotificationKafkaProperties;
import aston.lab.employeeserver.notification.NotificationMessage;
import aston.lab.employeeserver.notification.message.envelope.MessageEnvelope;
import aston.lab.employeeserver.notification.sender.kafka.exception.KafkaTopicResolverException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Map;

@RequiredArgsConstructor
@Component
public class KafkaTopicResolver {

    private final NotificationKafkaProperties notificationKafkaProperties;

    public String resolveTopic(NotificationMessage message) {
        String messageClass = getMessageClass(message);

        return notificationKafkaProperties.getTopics().entrySet().stream()
                .filter(entry -> entry.getValue().equals(messageClass))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(KafkaTopicResolverException::new);
    }

    private String getMessageClass(NotificationMessage message) {
        Object obj = message instanceof MessageEnvelope<?> ? ((MessageEnvelope<?>) message).getBody() : message;
        return obj.getClass().getSimpleName();
    }

}

