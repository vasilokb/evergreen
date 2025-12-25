package aston.lab.loanrequest.demo.integration.kafka.message.structure

import java.util.*

data class Headers(
    var notificationId: UUID,
    var createTimestamp: String,
    var serviceSource: String = "MS LoanRequest",
)