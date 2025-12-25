package aston.lab.authorizationserver.factory;

import aston.lab.authorizationserver.notification.NotificationMessage;
import aston.lab.authorizationserver.notification.message.envelope.MessageEnvelope;
import aston.lab.authorizationserver.notification.message.envelope.payload.PasswordResetPayload;
import aston.lab.authorizationserver.notification.message.envelope.payload.PasswordUpdateByAdminPayload;
import aston.lab.authorizationserver.notification.message.envelope.payload.PasswordUpdatePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.UUID;

@RequiredArgsConstructor
@Component
public class NotificationMessageFactory {

    private static final String NOTIFICATION_CHANNEL_EMAIL = "email";

    public NotificationMessage createPasswordUpdateMessage(String recipient, UUID id) {
        return new MessageEnvelope<>(NOTIFICATION_CHANNEL_EMAIL, recipient, new PasswordUpdatePayload(id));
    }

    public NotificationMessage createPasswordUpdateByAdminMessage(String recipient, String message) {
        return new MessageEnvelope<>(
                NOTIFICATION_CHANNEL_EMAIL,
                recipient,
                new PasswordUpdateByAdminPayload(recipient, message)
        );
    }

    public NotificationMessage createPasswordResetMessage(String recipient, String code) {
        return new MessageEnvelope<>(NOTIFICATION_CHANNEL_EMAIL, recipient, new PasswordResetPayload(code));
    }

}

