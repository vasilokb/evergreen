package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryScoreResponseDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CreditHistoryScoreMapper {

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "creditHistory")
    @Mapping(target = "status", constant = "success")
    @Mapping(target = "message",
            constant = "Показатель кредитной истории успешно рассчитан и сохранен в базе данных")
    CreditHistoryScoreResponseDto toCreditHistoryScoreResponseDto(Score score);

}
