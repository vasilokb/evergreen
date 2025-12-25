package aston.lab.loanrequest.demo.data.model.listener

import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.repository.LoanStatusRepository
import aston.lab.loanrequest.demo.integration.kafka.listener.event.LoanRequestChangeStatusEvent
import aston.lab.loanrequest.demo.integration.kafka.message.structure.KafkaBody
import jakarta.persistence.PostUpdate
import jakarta.persistence.PrePersist
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager

@Component
class LoanRequestListener(
    @Lazy private val loanStatusRepository: LoanStatusRepository,
    private val applicationEventPublisher: ApplicationEventPublisher,
) {
    companion object {
        private val log: Logger = LoggerFactory.getLogger(LoanRequestListener::class.java)
    }

    @PrePersist
    fun setDefaultStatus(entity: LoanRequest) {
        if (entity.status == null) {
            entity.status = loanStatusRepository.findByName("DRAFT")
                .orElseThrow { IllegalStateException("Default status 'DRAFT' not found in database") }
        }
    }

    @PostUpdate
    fun sendKafkaIfStatusChanged(entity: LoanRequest) {
        if (entity.status?.id != entity.oldStatusId) {
            val newStatus = entity.status
            val clientId = entity.clientId
            val kafkaBody = KafkaBody(
                requestId = entity.requestId!!,
                mainRequestId = entity.mainRequestId,
                nameClient = entity.nameClient,
                status = newStatus?.description!!
            )
            if (newStatus.name == Status.REJECTED_BY_BANK_INITIATIVE.name ||
                newStatus.name == Status.PRELIMINARY_APPROVED.name
            ) {
                TransactionSynchronizationManager.registerSynchronization(
                    object : TransactionSynchronization {
                        override fun afterCommit() {
                            log.info("Статус заявки ${entity.requestId} изменился на ${entity.status?.name}")
                            applicationEventPublisher.publishEvent(
                                LoanRequestChangeStatusEvent(
                                    kafkaBody = kafkaBody,
                                    clientId = clientId,
                                    newStatus = newStatus.name
                                )
                            )
                        }
                    }
                )
            }
        }
    }
}
