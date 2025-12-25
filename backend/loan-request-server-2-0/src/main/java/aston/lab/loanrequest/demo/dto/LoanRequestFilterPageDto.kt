package aston.lab.loanrequest.demo.dto

import java.math.BigDecimal
import java.time.LocalDate

class LoanRequestFilterPageDto (
    val mainRequestId: String? = null,
    val nameClient: String? = null,
    val innClient: String? = null,
    val amount: BigDecimal? = null,
    val termMonths: Int? = null,
    val purposeId: Int? = null,
    val statusId: Int? = null,
    val createDateFrom: LocalDate? = null,
    val createDateTo: LocalDate? = null,
    val page: Int,
    val pageSize: Int,
)