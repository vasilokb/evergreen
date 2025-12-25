package aston.lab.authorizationserver.factory;

import aston.lab.authorizationserver.notification.NotificationMessage;
import aston.lab.authorizationserver.notification.message.envelope.MessageEnvelope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ExtendWith(MockitoExtension.class)
class NotificationMessageFactoryTest {

    private NotificationMessageFactory notificationMessageFactory;

    @BeforeEach
    void setUp() {
        notificationMessageFactory = new NotificationMessageFactory();
    }

    @Test
    @DisplayName("Все сообщения должны использовать email канал")
    void allMessages_ShouldUseEmailChannel() {

        String recipient = "test@example.com";
        UUID id = UUID.randomUUID();
        String adminMessage = "Test message";
        String resetCode = "654321";

        NotificationMessage updateMessage = notificationMessageFactory.createPasswordUpdateMessage(recipient, id);
        NotificationMessage adminUpdateMessage = notificationMessageFactory.createPasswordUpdateByAdminMessage(recipient, adminMessage);
        NotificationMessage resetMessage = notificationMessageFactory.createPasswordResetMessage(recipient, resetCode);

        assertThat(((MessageEnvelope<?>) updateMessage).getChannel()).isEqualTo("email");
        assertThat(((MessageEnvelope<?>) adminUpdateMessage).getChannel()).isEqualTo("email");
        assertThat(((MessageEnvelope<?>) resetMessage).getChannel()).isEqualTo("email");
    }

    @Test
    @DisplayName("Должен корректно обрабатывать разные форматы email получателя")
    void createPasswordUpdateMessage_WithDifferentEmailFormats_ShouldCreateMessages() {

        String[] emailFormats = {
                "simple@example.com",
                "user.name@domain.com",
                "user+tag@domain.com",
                "user@sub.domain.com",
                "UPPERCASE@EXAMPLE.COM",
                "123numbers@domain.com"
        };
        UUID id = UUID.randomUUID();

        for (String email : emailFormats) {

            NotificationMessage message = notificationMessageFactory.createPasswordUpdateMessage(email, id);

            assertThat(message).isNotNull();
            assertThat(((MessageEnvelope<?>) message).getRecipient()).isEqualTo(email);
        }
    }

    @Test
    @DisplayName("Должен создавать валидные объекты MessageEnvelope")
    void createdMessages_ShouldBeValidMessageEnvelopes() {

        String recipient = "test@example.com";
        UUID id = UUID.randomUUID();
        String adminMessage = "Test";
        String resetCode = "123456";

        NotificationMessage updateMessage = notificationMessageFactory.createPasswordUpdateMessage(recipient, id);
        NotificationMessage adminUpdateMessage = notificationMessageFactory.createPasswordUpdateByAdminMessage(recipient, adminMessage);
        NotificationMessage resetMessage = notificationMessageFactory.createPasswordResetMessage(recipient, resetCode);

        assertThat(updateMessage.toString()).isNotBlank();
        assertThat(adminUpdateMessage.toString()).isNotBlank();
        assertThat(resetMessage.toString()).isNotBlank();

        assertThat(updateMessage.hashCode()).isNotEqualTo(adminUpdateMessage.hashCode());
        assertThat(adminUpdateMessage.hashCode()).isNotEqualTo(resetMessage.hashCode());

    }

    @Test
    @DisplayName("Многократные вызовы с одинаковыми параметрами должны создавать разные объекты")
    void multipleCalls_WithSameParameters_ShouldCreateDifferentObjects() {

        String recipient = "multiple@example.com";
        UUID id = UUID.randomUUID();
        String adminMessage = "Same message";
        String resetCode = "999999";

        NotificationMessage message1 = notificationMessageFactory.createPasswordUpdateMessage(recipient, id);
        NotificationMessage message2 = notificationMessageFactory.createPasswordUpdateMessage(recipient, id);

        NotificationMessage adminMessage1 = notificationMessageFactory.createPasswordUpdateByAdminMessage(recipient, adminMessage);
        NotificationMessage adminMessage2 = notificationMessageFactory.createPasswordUpdateByAdminMessage(recipient, adminMessage);

        NotificationMessage resetMessage1 = notificationMessageFactory.createPasswordResetMessage(recipient, resetCode);
        NotificationMessage resetMessage2 = notificationMessageFactory.createPasswordResetMessage(recipient, resetCode);

        assertThat(message1).isNotSameAs(message2);
        assertThat(adminMessage1).isNotSameAs(adminMessage2);
        assertThat(resetMessage1).isNotSameAs(resetMessage2);
    }

}
