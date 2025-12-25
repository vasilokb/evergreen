package aston.lab.orchestratorserver.service.impl;

import aston.lab.orchestratorserver.config.ConfigFeignClient;
import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.ClientEmailResponseDto;
import aston.lab.orchestratorserver.dto.LimitExpirationNotificationRequestDto;
import aston.lab.orchestratorserver.dto.LimitWithClientInfoResponseDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.LoanRequestInfoDto;
import aston.lab.orchestratorserver.service.ProcessingLimitService;
import aston.lab.orchestratorserver.service.mapper.LimitWithClientInfoMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProcessingLimitServiceImpl implements ProcessingLimitService {

    private final ConfigFeignClient feignClient;

    private final LimitWithClientInfoMapper mapper;

    @Override
    public List<LimitWithClientInfoResponseDto> aggregateClientData(
            UUID xRequestId,
            List<LimitExpirationNotificationRequestDto> listExpirationNotification) {
        List<UUID> loanRequestIds = listExpirationNotification.stream()
                .map(LimitExpirationNotificationRequestDto::getLoanRequestId)
                .toList();

        List<LoanRequestInfoDto> loanRequestInfoList =
                feignClient.getLoanRequestFeignClient().getLoanRequestInfoByIds(loanRequestIds);

        Map<UUID, LoanRequestInfoDto> loanRequestInfoMap = loanRequestInfoList.stream()
                .collect(Collectors.toMap(LoanRequestInfoDto::getRequestId, Function.identity()));

        List<UUID> clientIds = loanRequestInfoList.stream()
                .map(LoanRequestInfoDto::getClientId)
                .toList();

        List<ChannelNotificationDto> channelNotifications = feignClient
                .getClientFeignClient()
                .getChannelNotification(clientIds, xRequestId)
                .getBody();

        Map<UUID, ChannelNotificationDto> clientContactMap = channelNotifications.stream()
                .collect(
                        Collectors.toMap(ChannelNotificationDto::getClientId, Function.identity()));

        return listExpirationNotification.stream()
                .map(notification -> {
                    LoanRequestInfoDto loanRequestInfoDto =
                            loanRequestInfoMap.get(notification.getLoanRequestId());
                    ChannelNotificationDto clientData =
                            clientContactMap.get(loanRequestInfoDto.getClientId());

                    return mapper.merge(notification, loanRequestInfoDto, clientData);
                })
                .toList();
    }

    @Override
    public List<ClientEmailResponseDto> getClientEmailData(
            UUID xRequestId, List<UUID> loanRequestIds) {
        List<LoanRequestInfoDto> loanRequests =
                feignClient.getLoanRequestFeignClient().getLoanRequestInfoByIds(loanRequestIds);

        List<UUID> clientIds = loanRequests.stream()
                .map(LoanRequestInfoDto::getClientId)
                .distinct()
                .toList();

        ResponseEntity<List<ChannelNotificationDto>> response =
                feignClient.getClientFeignClient().getChannelNotification(clientIds, xRequestId);
        List<ChannelNotificationDto> notifications =
                response.getBody() != null ? response.getBody() : List.of();

        Map<UUID, ChannelNotificationDto> clientEmailMap = notifications.stream()
                .collect(
                        Collectors.toMap(ChannelNotificationDto::getClientId, Function.identity()));

        return loanRequests.stream()
                .map(loan -> {
                    ChannelNotificationDto clientData = clientEmailMap.get(loan.getClientId());
                    String email = clientData != null ? clientData.getRecipient() : null;

                    return new ClientEmailResponseDto(
                            loan.getRequestId(),
                            loan.getNameClient(),
                            loan.getClientId(),
                            loan.getMainRequestId(),
                            loan.getStatus(),
                            email);
                })
                .toList();
    }
}
