package aston.lab.authorizationserver.notification.message.envelope.payload;

import aston.lab.authorizationserver.notification.message.envelope.MessageEnvelopePayload;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Data
public class PasswordUpdateByAdminPayload implements MessageEnvelopePayload {

    private final String login;
    private final String message;

}
