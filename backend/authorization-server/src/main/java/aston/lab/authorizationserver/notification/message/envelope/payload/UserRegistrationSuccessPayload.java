package aston.lab.authorizationserver.notification.message.envelope.payload;

import aston.lab.authorizationserver.notification.message.envelope.MessageEnvelopePayload;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Data
@Builder
@RequiredArgsConstructor
public class UserRegistrationSuccessPayload implements MessageEnvelopePayload {

    private final UUID id;
    private final String firstName;
    private final String middleName;
    private final String lastName;
    private final String password;

}
