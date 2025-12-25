package aston.lab.orchestratorserver.service;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.SubRequestIdDto;
import java.util.UUID;

public interface ProcessingLoanDealService {

    ChannelNotificationDto getChannelNotification(UUID requestId, SubRequestIdDto subRequestIdDto);
}
