package aston.lab.loanrequest.demo.service.mapper

import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.integration.limit.dto.response.LimitInfoResponseDto
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto
import org.springframework.stereotype.Component

@Component
class LoanRequestLimitResponseDtoMapper {

    fun toDto(
        loanRequest: LoanRequest, limitInfoResponseDto: LimitInfoResponseDto?
    ): LoanRequestLimitResponseDto {
        return LoanRequestLimitResponseDto(
            loanRequest.mainRequestId,
            loanRequest.requestId!!,
            loanRequest.nameClient,
            loanRequest.innClient,
            loanRequest.amount,
            loanRequest.termMonths.toInt(),
            loanRequest.purpose.id,
            loanRequest.createDate.toLocalDate(),
            loanRequest.status?.id!!,
            loanRequest.closeDate?.toLocalDate(),
            limitInfoResponseDto?.approvedAmount,
            limitInfoResponseDto?.approvedTermMonths
        )
    }

}