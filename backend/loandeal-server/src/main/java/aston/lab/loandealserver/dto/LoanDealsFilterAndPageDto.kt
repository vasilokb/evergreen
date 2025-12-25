package aston.lab.loandealserver.dto

import java.math.BigDecimal
import java.time.OffsetDateTime

data class LoanDealsFilterAndPageDto(
    val creditNumber: String? = null,
    val nameClient: String? = null,
    val innClient: String? = null,
    val approvedAmount: BigDecimal? = null,
    val takenAmount: BigDecimal? = null,
    val approvedRate: BigDecimal? = null,
    val termTranche: Int? = null,
    val createDateFrom: OffsetDateTime? = null,
    val createDateTo: OffsetDateTime? = null,
    val remainingAmount: BigDecimal? = null,
    val status: String? = null,
    val agreement: Boolean? = null,
    val agreementStatus: String? = null,
    val page: Int,
    val pageSize: Int,
    val sortBy: String,
    val sortDirection: String
)
