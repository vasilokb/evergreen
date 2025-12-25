package aston.lab.authorizationserver.notification.message.envelope.payload;

import aston.lab.authorizationserver.notification.message.envelope.MessageEnvelopePayload;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class PasswordResetPayload implements MessageEnvelopePayload {

    private final String resetCode;

}
