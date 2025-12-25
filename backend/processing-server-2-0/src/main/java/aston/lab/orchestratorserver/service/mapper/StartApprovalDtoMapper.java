package aston.lab.orchestratorserver.service.mapper;

import aston.lab.orchestratorserver.data.model.Saga;
import aston.lab.orchestratorserver.dto.PendingSagaResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StartApprovalDtoMapper {

    @Mapping(source = "id", target = "sagaId")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "scenarioType", target = "scenarioType")
    @Mapping(source = "initiator", target = "initiator")
    @Mapping(source = "createdAt", target = "createdAt")
    PendingSagaResponseDto toDto(Saga saga);

}
