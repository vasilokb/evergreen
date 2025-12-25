package aston.lab.currentaccount.integration.orchestrator.service.impl;

import aston.lab.currentaccount.integration.orchestrator.dto.ProcessingClientDataDto;
import aston.lab.currentaccount.integration.orchestrator.feign.ProcessingServiceClient;
import aston.lab.currentaccount.integration.orchestrator.service.ProcessingChannelDataService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProcessingChannelDataServiceImpl implements ProcessingChannelDataService {

    private final ProcessingServiceClient processingServiceClient;

    @Override
    public List<ProcessingClientDataDto> getClientsChannelData(List<UUID> clientIds) {
        return processingServiceClient
                .getChannelNotification(UUID.randomUUID(), clientIds)
                .getClients();
    }

}
