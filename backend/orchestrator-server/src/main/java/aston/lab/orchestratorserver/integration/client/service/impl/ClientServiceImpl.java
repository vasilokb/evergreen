package aston.lab.orchestratorserver.integration.client.service.impl;

import aston.lab.orchestratorserver.config.ConfigFeignClient;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.integration.client.service.ClientService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ConfigFeignClient feignClient;

    @Override
    public ResponseEntity<List<ChannelNotificationDto>> getChannelNotification(
            List<UUID> clientIds, UUID responseId) {
        return feignClient.getClientFeignClient().getChannelNotification(clientIds, responseId);
    }
}
