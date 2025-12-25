package aston.lab.notificationsserver.integration.kafka


import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import aston.lab.notificationsserver.integration.kafka.dto.body.LoanRequestStatusChangedBody
import aston.lab.notificationsserver.mapper.KafkaMessageMapper
import aston.lab.notificationsserver.service.NotificationsService
import com.fasterxml.jackson.core.type.TypeReference
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class LoanRequestKafkaListener(
    private val kafkaMessageMapper: KafkaMessageMapper,
    private val notificationsService: NotificationsService,
) {

    @KafkaListener(
        topics = ["\${spring.kafka.topic.loan-request.rejected-status}",
            "\${spring.kafka.topic.loan-request.preliminary-approved-status}"],
        groupId = "loan-request-notification-group",
        containerFactory = "kafkaListenerContainerFactory",
    )
    fun statusChangedConsume(message: ConsumerRecord<String, String>) {
        val kafkaMessageDto = kafkaMessageMapper.toDto(
            message,
            object : TypeReference<KafkaMessageDto.Value<LoanRequestStatusChangedBody>>() {})
        notificationsService.saveByKafkaMessage(kafkaMessageDto, TemplateName.LOAN_REQUEST_STATUS_CHANGED)
    }

}