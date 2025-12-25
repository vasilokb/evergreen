package aston.lab.orchestratorserver.service;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;

public interface ProcessingClientService {

    ResponseEntity<List<ChannelNotificationDto>> getNotificationChannels(
            UUID requestId, List<ClientIdDto> listClientIds);
}
