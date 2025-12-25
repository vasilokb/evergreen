package aston.lab.employeeserver.notification.message.envelope;

import aston.lab.employeeserver.notification.NotificationMessage;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Data
public class MessageEnvelope<T extends MessageEnvelopePayload> implements NotificationMessage {

    private final String channel;
    private final String recipient;
    private final T body;

}
