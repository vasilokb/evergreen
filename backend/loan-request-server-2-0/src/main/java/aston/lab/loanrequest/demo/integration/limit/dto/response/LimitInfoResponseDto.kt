package aston.lab.loanrequest.demo.integration.limit.dto.response

import java.math.BigDecimal
import java.util.UUID

data class LimitInfoResponseDto(
    val limitId: UUID,
    val loanRequestId: UUID,
    val approvedAmount: BigDecimal,
    val approvedTermMonths: Int,
    val remainingAmount: Long
)
