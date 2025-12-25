package aston.lab.loanrequest.demo.integration.kafka.listener

import aston.lab.loanrequest.demo.configuration.kafka.Topic
import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.integration.kafka.listener.event.LoanRequestChangeStatusEvent
import aston.lab.loanrequest.demo.integration.kafka.service.KafkaProducerService
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component

@Component
class LoanRequestStatusChangeHandler(
    @Qualifier("kafkaProducerServiceImpl")
    private val kafkaProducerService: KafkaProducerService,
) {

    @Async
    @EventListener
    fun handleStatusChange(event: LoanRequestChangeStatusEvent) {
        when (event.newStatus) {
            Status.REJECTED_BY_BANK_INITIATIVE.name ->
                kafkaProducerService.sendMessageIntoResponseStatusTopic(
                    event.kafkaBody,
                    event.clientId,
                    Topic.REJECTED
                )

            Status.PRELIMINARY_APPROVED.name ->
                kafkaProducerService.sendMessageIntoResponseStatusTopic(
                    event.kafkaBody,
                    event.clientId,
                    Topic.PRELIMINARY_APPROVED
                )
        }
    }
}