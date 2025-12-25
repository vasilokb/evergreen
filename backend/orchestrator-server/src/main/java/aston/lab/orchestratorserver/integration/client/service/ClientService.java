package aston.lab.orchestratorserver.integration.client.service;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

public interface ClientService {

    ResponseEntity<List<ChannelNotificationDto>> getChannelNotification(
            List<UUID> clientIds, UUID responseId);
}
