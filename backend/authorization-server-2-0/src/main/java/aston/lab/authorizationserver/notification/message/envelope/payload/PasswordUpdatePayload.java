package aston.lab.authorizationserver.notification.message.envelope.payload;

import aston.lab.authorizationserver.notification.message.envelope.MessageEnvelopePayload;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class PasswordUpdatePayload implements MessageEnvelopePayload {

    private final UUID id;

}

