package aston.lab.notificationsserver.service

import aston.lab.notificationsserver.data.model.Notification
import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.dto.response.NotificationsPageResponseDto
import aston.lab.notificationsserver.integration.kafka.dto.KafkaMessageDto
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification

interface NotificationsService {

    fun search(spec: Specification<Notification>, pageable: Pageable): NotificationsPageResponseDto

    fun saveByKafkaMessage(message: KafkaMessageDto<*>, templateName: TemplateName)
}
