package aston.lab.employeeserver.factory;

import aston.lab.employeeserver.data.postgres.model.Employee;
import aston.lab.employeeserver.mapper.NotificationMapper;
import aston.lab.employeeserver.notification.NotificationMessage;
import aston.lab.employeeserver.notification.message.envelope.MessageEnvelope;
import aston.lab.employeeserver.notification.message.envelope.payload.ProfileUpdatePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.UUID;

@RequiredArgsConstructor
@Component
public class NotificationMessageFactory {

    private static final String NOTIFICATION_CHANNEL_EMAIL = "email";

    private final NotificationMapper notificationMapper;

    public NotificationMessage createUserRegistrationSuccess(String recipient, Employee employee) {
        return new MessageEnvelope<>(
                NOTIFICATION_CHANNEL_EMAIL,
                recipient,
                notificationMapper.toUserRegistrationSuccessPayload(employee)
        );
    }

    public NotificationMessage createProfileUpdateMessage(String recipient, UUID id, ProfileUpdatePayload payload) {
        return new MessageEnvelope<>(
                NOTIFICATION_CHANNEL_EMAIL,
                recipient,
                payload);
    }

}
