package aston.lab.orchestratorserver.service.impl;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientIdDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import aston.lab.orchestratorserver.exception.DataNotFoundException;
import aston.lab.orchestratorserver.integration.client.service.ClientService;
import aston.lab.orchestratorserver.integration.loanrequest.service.LoanRequestService;
import aston.lab.orchestratorserver.service.ProcessingLoanDealService;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProcessingLoanDealServiceImpl implements ProcessingLoanDealService {

    private final LoanRequestService loanRequestService;
    private final ClientService clientService;

    @Override
    public ChannelNotificationDto getChannelNotification(
            UUID requestId, SubRequestIdDto subRequestIdDto) {
        ClientIdDto clientIdDto =
                loanRequestService.getClientIdBySubRequestId(subRequestIdDto, requestId);
        UUID clientId = clientIdDto.getClientId();
        ResponseEntity<List<ChannelNotificationDto>> channelNotificationDtoResponseEntity =
                clientService.getChannelNotification(List.of(clientId), requestId);
        ChannelNotificationDto channelNotificationDto;
        try {
            channelNotificationDto = Objects.requireNonNull(
                            channelNotificationDtoResponseEntity.getBody())
                    .get(0);
        } catch (NullPointerException | IndexOutOfBoundsException e) {
            throw new DataNotFoundException("Клиент с id: " + clientId + " не найден");
        }
        return channelNotificationDto;
    }
}
