package aston.lab.loanrequest.demo.integration.kafka.listener.event

import aston.lab.loanrequest.demo.integration.kafka.message.structure.KafkaBody
import java.util.*

data class LoanRequestChangeStatusEvent(
    val clientId: UUID,
    val newStatus: String,
    val kafkaBody: KafkaBody,
)