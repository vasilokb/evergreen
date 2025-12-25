package aston.lab.loandealserver.integration.kafka.producer

import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.integration.kafka.dto.DealApprovalMessageDto
import aston.lab.loandealserver.integration.processing.service.ProcessingService
import aston.lab.loandealserver.service.DealApprovalNotificationService
import aston.lab.loandealserver.service.mapper.DealApprovalNotificationDtoMapper
import aston.lab.loanrequest.demo.configuration.retry.RetryConfig
import feign.FeignException
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.messaging.support.MessageBuilder
import org.springframework.retry.annotation.Backoff
import org.springframework.retry.annotation.Recover
import org.springframework.retry.annotation.Retryable
import org.springframework.stereotype.Service

@Service
class DealApprovalNotificationProducerService(
    private val kafkaTemplate: KafkaTemplate<String, DealApprovalMessageDto>,
    private val mapper: DealApprovalNotificationDtoMapper,
    private val processingService: ProcessingService,
) : DealApprovalNotificationService {

    private val log = LoggerFactory.getLogger(DealApprovalNotificationProducerService::class.java)

    @Retryable(
        value = [FeignException::class],
        maxAttempts = RetryConfig.MAX_ATTEMPTS,
        backoff =
            Backoff(
                delay = RetryConfig.DELAY,
                multiplier = RetryConfig.MULTIPLIER,
                maxDelay = RetryConfig.MAX_DELAY
            )
    )
    override fun sendNotification(loanDeal: LoanDeal) {
        val channelNotificationDto =
            processingService.getChannelNotificationClient(loanDeal.dealRequest!!.subRequestId)
        val payload = mapper.toDto(loanDeal, channelNotificationDto)
        val message =
            MessageBuilder.withPayload(payload.value)
                .setHeader("notificationID", payload.headers.notificationID.toByteArray())
                .setHeader("channel", payload.headers.channel.toByteArray())
                .apply { payload.headers.info?.let { setHeader("info", it.toByteArray()) } }
                .build()

        kafkaTemplate.send(message).whenComplete { result, ex ->
            if (ex != null) {
                log.error("Ошибка при отправке: {}", ex.message, ex)
            } else {
                val meta = result.recordMetadata
                log.info(
                    "Сообщение отправлено: topic={}, partition={}, offset={}",
                    meta.topic(),
                    meta.partition(),
                    meta.offset()
                )
            }
        }
    }

    @Recover
    fun recoverFromFeignException(e: FeignException, loanDeal: LoanDeal) {
        log.error(
            "Ошибка формирования сообщения для loanDeal: ${loanDeal.dealId}. Ошибка запроса к orchestratorService:",
            e
        )
    }
}
