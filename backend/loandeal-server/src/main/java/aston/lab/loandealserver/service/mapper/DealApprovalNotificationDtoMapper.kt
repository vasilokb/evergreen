package aston.lab.loandealserver.service.mapper

import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.integration.kafka.dto.DealApprovalBodyDto
import aston.lab.loandealserver.integration.kafka.dto.DealApprovalHeadersDto
import aston.lab.loandealserver.integration.kafka.dto.DealApprovalMessageDto
import aston.lab.loandealserver.integration.kafka.dto.DealApprovalNotificationDto
import aston.lab.loandealserver.integration.processing.dto.respose.ChannelNotificationDto
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class DealApprovalNotificationDtoMapper {

    fun toDto(
        loanDeal: LoanDeal,
        channelNotificationDto: ChannelNotificationDto
    ): DealApprovalNotificationDto {
        val dealRequest =
            checkNotNull(loanDeal.dealRequest) {
                "DealRequest должен быть установлен для утверждения"
            }
        val dealLimit =
            checkNotNull(loanDeal.dealLimit) { "DealLimit должен быть установлен для утверждения" }

        return DealApprovalNotificationDto(
            key = null,
            headers =
                DealApprovalHeadersDto(
                    notificationID = UUID.randomUUID().toString(),
                    channel = "email",
                    info = null
                ),
            value =
                DealApprovalMessageDto(
                    recipient = channelNotificationDto.recipient,
                    channel = "email",
                    body =
                        DealApprovalBodyDto(
                            dealId = loanDeal.dealId!!,
                            creditNumber = loanDeal.creditNumber,
                            nameClient = dealRequest.nameClient,
                            termTranche = dealLimit.approvedTermMonths,
                            takenAmount = dealRequest.takenAmount,
                            approvedRate = dealLimit.approvedRate
                        )
                )
        )
    }
}
