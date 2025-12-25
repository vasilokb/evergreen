package aston.lab.authorizationserver.factory;

import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.authorizationserver.mapper.NotificationMapper;
import aston.lab.authorizationserver.notification.NotificationMessage;
import aston.lab.authorizationserver.notification.message.envelope.MessageEnvelope;
import aston.lab.authorizationserver.notification.message.envelope.payload.PasswordResetPayload;
import aston.lab.authorizationserver.notification.message.envelope.payload.PasswordUpdateByAdminPayload;
import aston.lab.authorizationserver.notification.message.envelope.payload.PasswordUpdatePayload;
import aston.lab.authorizationserver.notification.message.envelope.payload.UpdateAccountStatusPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@RequiredArgsConstructor
@Component
public class NotificationMessageFactory {

    private static final String NOTIFICATION_CHANNEL_EMAIL = "email";

    private final NotificationMapper notificationMapper;

    public NotificationMessage createPasswordUpdateMessage(String recipient, UUID id) {
        return new MessageEnvelope<>(NOTIFICATION_CHANNEL_EMAIL, recipient, new PasswordUpdatePayload(id));
    }

    public NotificationMessage createUpdateAccountStatusMessage(String recipient, UUID id, AccountStatus status) {
        return new MessageEnvelope<>(NOTIFICATION_CHANNEL_EMAIL, recipient, new UpdateAccountStatusPayload(id, status));
    }

    public NotificationMessage createPasswordResetMessage(String recipient, String code) {
        return new MessageEnvelope<>(NOTIFICATION_CHANNEL_EMAIL, recipient, new PasswordResetPayload(code));
    }

    public NotificationMessage createProfileUpdateMessage(String recipient, UUID id, UpdateEmployeeDataDto updateEmployeeDataDto) {
        return new MessageEnvelope<>(
                NOTIFICATION_CHANNEL_EMAIL,
                recipient,
                notificationMapper.toProfileUpdatePayload(id, updateEmployeeDataDto));
    }

    public NotificationMessage createUserRegistrationSuccess(String recipient, Employee employee, String password) {
        return new MessageEnvelope<>(
                NOTIFICATION_CHANNEL_EMAIL,
                recipient,
                notificationMapper.toUserRegistrationSuccessPayload(password, employee)
        );
    }

    public NotificationMessage createPasswordUpdateByAdminMessage(String recipient, String message) {
        return new MessageEnvelope<>(
                NOTIFICATION_CHANNEL_EMAIL,
                recipient,
                new PasswordUpdateByAdminPayload(recipient, message)
        );
    }

}
