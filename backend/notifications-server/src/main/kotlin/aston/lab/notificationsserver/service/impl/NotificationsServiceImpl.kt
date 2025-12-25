package aston.lab.notificationsserver.service.impl

import aston.lab.notificationsserver.data.model.Notification
import aston.lab.notificationsserver.data.model.enums.Status
import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.data.repository.NotificationsRepository
import aston.lab.notificationsserver.dto.response.NotificationsPageResponseDto
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import aston.lab.notificationsserver.mapper.NotificationMapper
import aston.lab.notificationsserver.service.NotificationsService
import aston.lab.notificationsserver.service.TemplateService
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NotificationsServiceImpl(
    private val repository: NotificationsRepository,
    @Qualifier("notificationMapperImpl") private val notificationMapper: NotificationMapper,
    private val mapper: ObjectMapper,
    private val templateService: TemplateService
) : NotificationsService {

    override fun search(spec: Specification<Notification>, pageable: Pageable): NotificationsPageResponseDto {
        val paging = PageRequest.of(
            pageable.pageNumber - 1,
            pageable.pageSize,
            pageable.sort
        )

        val findAll = repository.findAll(spec, paging)

        return notificationMapper.pageToNotificationsPageResponseDto(findAll)
    }

    @Transactional
    override fun saveByKafkaMessage(message: KafkaMessageDto<*>, templateName: TemplateName) {
        repository.insertNotification(
            id = message.headers.notificationId,
            status = Status.PENDING.name,
            channel = message.value.channel.description,
            createTime = message.headers.createTimestamp,
            templateId = templateService.getTemplateByTemplateName(templateName).id!!,
            recipient = message.value.recipient,
            phoneNumber = message.value.phoneNumber,
            serviceSource = message.headers.serviceSource.description,
            kafkaBody = mapper.writeValueAsString(message.value.body),
        )
    }
}
