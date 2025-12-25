package aston.lab.employeeserver.service.impl;

import aston.lab.employeeserver.notification.NotificationSender;
import aston.lab.employeeserver.notification.message.envelope.MessageEnvelope;
import aston.lab.employeeserver.notification.message.envelope.payload.UserRegistrationSuccessKafkaPayload;
import aston.lab.employeeserver.service.EmployeeNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeNotificationServiceImpl implements EmployeeNotificationService {

    private final NotificationSender notificationSender;

    public void notifyOnSuccessfulRegistration(UUID employeeId, String firstName, String middleName, String lastName, String password) {
        UserRegistrationSuccessKafkaPayload payload = new UserRegistrationSuccessKafkaPayload(
                employeeId,
                firstName,
                middleName,
                lastName,
                password
        );
        MessageEnvelope<UserRegistrationSuccessKafkaPayload> message = new MessageEnvelope<>(
                "email",
                employeeId.toString(),
                payload
        );
        notificationSender.send(message);
    }

}
