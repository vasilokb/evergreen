package aston.lab.orchestratorserver.service.mapper;

import aston.lab.orchestratorserver.dto.ChannelNotificationDto;
import aston.lab.orchestratorserver.dto.LimitExpirationNotificationRequestDto;
import aston.lab.orchestratorserver.dto.LimitWithClientInfoResponseDto;
import aston.lab.orchestratorserver.integration.loanrequest.dto.response.LoanRequestInfoDto;
import org.springframework.stereotype.Component;

@Component
public class LimitWithClientInfoMapper {

    public LimitWithClientInfoResponseDto merge(
            LimitExpirationNotificationRequestDto limitExpirationNotification,
            LoanRequestInfoDto loanRequestInfo,
            ChannelNotificationDto contactData) {

        return LimitWithClientInfoResponseDto.builder()
                .recipient(contactData.getRecipient())
                .requestId(loanRequestInfo.getRequestId())
                .mainRequestId(loanRequestInfo.getMainRequestId())
                .nameClient(loanRequestInfo.getNameClient())
                .status(loanRequestInfo.getStatus())
                .decisionValidUntil(limitExpirationNotification.getDecisionValidUntil())
                .build();
    }
}
