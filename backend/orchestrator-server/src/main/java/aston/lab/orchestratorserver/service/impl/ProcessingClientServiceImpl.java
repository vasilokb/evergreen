package aston.lab.orchestratorserver.service.impl;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.integration.client.service.ClientService;
import aston.lab.orchestratorserver.service.ProcessingClientService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProcessingClientServiceImpl implements ProcessingClientService {

    private final ClientService clientService;

    @Override
    public ResponseEntity<List<ChannelNotificationDto>> getNotificationChannels(
            UUID requestId, List<ClientIdDto> listClientIds) {

        List<UUID> clientIds =
                listClientIds.stream().map(ClientIdDto::getClientId).toList();
        return clientService.getChannelNotification(clientIds, requestId);
    }
}
