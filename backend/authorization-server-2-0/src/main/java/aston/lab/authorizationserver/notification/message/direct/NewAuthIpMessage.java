package aston.lab.authorizationserver.notification.message.direct;

import aston.lab.authorizationserver.notification.NotificationMessage;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class NewAuthIpMessage implements NotificationMessage {

    private final UUID deviceId;
    private final String ipAddress;

}

