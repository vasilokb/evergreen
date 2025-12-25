package aston.lab.orchestratorserver.controller;

import aston.lab.orchestratorserver.api.ClientProcessingApi;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.service.ProcessingClientService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1.0/orchestrator")
@RequiredArgsConstructor
public class ProcessingClientController implements ClientProcessingApi {

    private final ProcessingClientService processingClientService;

    @Override
    public ResponseEntity<List<ChannelNotificationDto>> getNotificationChannel(
            UUID xRequestID, List<ClientIdDto> clientIdDto) {
        return processingClientService.getNotificationChannels(xRequestID, clientIdDto);
    }
}
