package aston.lab.authorizationserver.notification.sender.kafka;

import aston.lab.authorizationserver.config.NotificationKafkaProperties;
import aston.lab.authorizationserver.notification.NotificationMessage;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
public class KafkaNotificationSenderTest {

    private KafkaNotificationSender kafkaNotificationSender;

    @Mock
    private NotificationKafkaProperties notificationKafkaProperties;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Mock
    private KafkaTopicResolver kafkaTopicResolver;

    @BeforeEach
    void setUp() {
        kafkaNotificationSender = new KafkaNotificationSender(
                notificationKafkaProperties,
                kafkaTemplate,
                kafkaTopicResolver
        );
    }

    @Test
    void sendWithSuccess() {
        // Arrange
        NotificationMessage message = new NotificationMessage() {
        };

        String topic = "test-topic";
        Mockito.when(kafkaTopicResolver.resolveTopic(message)).thenReturn(topic);

        // Act
        kafkaNotificationSender.send(message);

        // Assert
        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        Mockito.verify(kafkaTemplate).send(messageCaptor.capture());

        Message capturedMessage = messageCaptor.getValue();
        assert Objects.equals(capturedMessage.getHeaders().get(KafkaHeaders.TOPIC), topic);
        assert Objects.equals(capturedMessage.getPayload(), message);
    }

}
