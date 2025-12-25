package aston.lab.loanrequest.demo.integration.limit.dto.request

import java.util.UUID

data class LimitRequestLoanRequestIds(
    private val loanRequestId: List<UUID>
)
