package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.data.model.ScoreHistory;
import ru.astondevs.evergreen.scoring_server.dto.response.ScoreHistoryResponseDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ScoreHistoryMapper {

    @Mapping(target = "scoreDate", source = "entity.id.scoreDate")
    ScoreHistoryResponseDto toDto(ScoreHistory entity);

}
