package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.dto.response.ScorePointResponseDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ScorePointMapper {

    @Mapping(target = "scorePoint")
    ScorePointResponseDto toScorePointResponseDto(Score score);

}
