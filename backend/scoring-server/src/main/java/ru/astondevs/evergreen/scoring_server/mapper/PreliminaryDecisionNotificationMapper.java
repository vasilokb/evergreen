package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.dto.response.PreliminaryDecisionNotificationResponseDto;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PreliminaryDecisionNotificationMapper {

    @Mapping(target = "scoreId", source = "scoreId")
    @Mapping(target = "scorePoint", source = "scorePoint")
    PreliminaryDecisionNotificationResponseDto toPreliminaryDecisionNotificationResponseDto(UUID scoreId,
                                                                                            Integer scorePoint);

}
