package aston.lab.loandealserver.integration.kafka.dto

import java.math.BigDecimal
import java.util.UUID

data class DealApprovalBodyDto(
    val dealId: UUID,
    val creditNumber: String,
    val nameClient: String,
    val termTranche: Int,
    val takenAmount: BigDecimal,
    val approvedRate: BigDecimal
)
