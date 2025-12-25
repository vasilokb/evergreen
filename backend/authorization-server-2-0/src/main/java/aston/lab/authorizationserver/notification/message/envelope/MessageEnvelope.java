package aston.lab.authorizationserver.notification.message.envelope;

import aston.lab.authorizationserver.notification.NotificationMessage;
import lombok.Data;
import lombok.RequiredArgsConstructor;


@RequiredArgsConstructor
@Data
public class MessageEnvelope<T extends MessageEnvelopePayload> implements NotificationMessage {

    private final String channel;
    private final String recipient;
    private final T body;

}

