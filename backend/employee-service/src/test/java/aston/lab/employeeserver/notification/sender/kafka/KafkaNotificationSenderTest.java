package aston.lab.employeeserver.notification.sender.kafka;

import aston.lab.employeeserver.config.NotificationKafkaProperties;
import aston.lab.employeeserver.notification.NotificationMessage;
import aston.lab.employeeserver.notification.message.envelope.MessageEnvelope;
import aston.lab.employeeserver.notification.message.envelope.payload.UserRegistrationSuccessKafkaPayload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import java.util.Objects;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class KafkaNotificationSenderTest {

    private KafkaNotificationSender kafkaNotificationSender;

    @Mock
    private NotificationKafkaProperties notificationKafkaProperties;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Mock
    private KafkaTopicResolver kafkaTopicResolver;

    private final String EMPLOYEE_ID_STRING = "123e4567-e89b-12d3-a456-426614174000";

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

    @Test
    void sendUserRegistrationSuccessPayloadMessage_shouldBuildAndSendCorrectKafkaMessage() {
        UUID employeeId = UUID.fromString(EMPLOYEE_ID_STRING);
        String topic = "user-registration.success";

        var payload = new UserRegistrationSuccessKafkaPayload(
                employeeId,
                "Иван",
                "Иванович",
                "Иванов",
                "XZVhjfwuq182@hy!"
        );

        var envelope = new MessageEnvelope<>(
                "email",
                employeeId.toString(),
                payload
        );

        Mockito.when(kafkaTopicResolver.resolveTopic(envelope)).thenReturn(topic);
        Mockito.when(notificationKafkaProperties.getServiceSource()).thenReturn("employee-service");

        kafkaNotificationSender.send(envelope);

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        Mockito.verify(kafkaTemplate).send(captor.capture());

        Message<?> sentMessage = captor.getValue();

        assert sentMessage.getHeaders().get(KafkaHeaders.TOPIC).equals(topic);
        assert sentMessage.getHeaders().get(KafkaHeaders.KEY) == null;
        assert sentMessage.getHeaders().get("serviceSource").equals("employee-service");
        assert sentMessage.getHeaders().get("notificationId") != null;

        assert sentMessage.getPayload() instanceof MessageEnvelope;
        MessageEnvelope<?> sentEnvelope = (MessageEnvelope<?>) sentMessage.getPayload();

        assert sentEnvelope.getChannel().equals("email");
        assert sentEnvelope.getRecipient().equals(employeeId.toString());

        var sentPayload = (UserRegistrationSuccessKafkaPayload) sentEnvelope.getBody();
        assert sentPayload.getId().equals(employeeId);
        assert sentPayload.getFirstName().equals("Иван");
        assert sentPayload.getMiddleName().equals("Иванович");
        assert sentPayload.getLastName().equals("Иванов");
        assert sentPayload.getPassword().equals("XZVhjfwuq182@hy!");
    }

}