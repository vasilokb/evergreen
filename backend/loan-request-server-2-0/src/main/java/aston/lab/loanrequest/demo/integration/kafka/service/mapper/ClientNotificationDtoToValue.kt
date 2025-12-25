package aston.lab.loanrequest.demo.integration.kafka.service.mapper

import aston.lab.loanrequest.demo.integration.kafka.message.structure.KafkaBody
import aston.lab.loanrequest.demo.integration.kafka.message.structure.Value
import aston.lab.loanrequest.demo.integration.orchestrator.dto.ClientNotificationDto
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface ClientNotificationDtoToValue {

    @Mapping(target = "channel", constant = "email")
    fun toValue(dto: ClientNotificationDto, body: KafkaBody): Value
}
