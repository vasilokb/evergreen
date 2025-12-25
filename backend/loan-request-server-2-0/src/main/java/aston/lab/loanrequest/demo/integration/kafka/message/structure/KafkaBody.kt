package aston.lab.loanrequest.demo.integration.kafka.message.structure

import java.util.UUID

data class KafkaBody(

    var requestId: UUID,
    var mainRequestId: Long,
    var nameClient: String,
    var status: String,
)