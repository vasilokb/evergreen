package aston.lab.employeeserver.notification.message.envelope.payload;

import aston.lab.employeeserver.notification.message.envelope.MessageEnvelopePayload;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class UserRegistrationSuccessKafkaPayload implements MessageEnvelopePayload {

    private final UUID id;
    private final String firstName;
    private final String middleName;
    private final String lastName;
    private final String password;

}
