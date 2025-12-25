package aston.lab.currentaccount.integration.orchestrator.service;


import aston.lab.currentaccount.integration.orchestrator.dto.ProcessingClientDataDto;

import java.util.List;
import java.util.UUID;

public interface ProcessingChannelDataService {

    List<ProcessingClientDataDto> getClientsChannelData(List<UUID> clientIds);

}
