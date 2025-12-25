package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.dto.response.CalculateScorePointResponseDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CalculateScorePointMapper {

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "date", source = "scoreDate")
    @Mapping(target = "scorePoint")
    @Mapping(target = "message", constant = "Балл скоринга успешно рассчитан")
    CalculateScorePointResponseDto toCalculateScorePointResponseDto(Score score);

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "date", source = "scoreDate")
    @Mapping(target = "scorePoint")
    @Mapping(target = "message", constant = "Балл скоринга рассчитан. Отсутствует кредитная история из БКИ")
    CalculateScorePointResponseDto toAnotherCalculateScorePointResponseDto(Score score);

}
