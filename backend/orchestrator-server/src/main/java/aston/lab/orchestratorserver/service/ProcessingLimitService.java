package aston.lab.orchestratorserver.service;

import aston.lab.orchestratorserver.dto.ClientEmailResponseDto;
import aston.lab.orchestratorserver.dto.LimitExpirationNotificationRequestDto;
import aston.lab.orchestratorserver.dto.LimitWithClientInfoResponseDto;
import java.util.List;
import java.util.UUID;

public interface ProcessingLimitService {

    List<LimitWithClientInfoResponseDto> aggregateClientData(
            UUID xRequestId,
            List<LimitExpirationNotificationRequestDto> listExpirationNotification);

    List<ClientEmailResponseDto> getClientEmailData(UUID xRequestId, List<UUID> loanRequestIds);
}
