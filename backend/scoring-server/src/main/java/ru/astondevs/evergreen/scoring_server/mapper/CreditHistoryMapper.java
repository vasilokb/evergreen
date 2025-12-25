package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.data.model.CBHistory;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryResponseDto;
import java.math.BigDecimal;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CreditHistoryMapper {

    @Mapping(target = "id", source = "cbHistory.id")
    @Mapping(target = "clientId", source = "cbHistory.client.id")
    @Mapping(target = "cbHistory", source = "creditHistoryIndicator")
    CreditHistoryResponseDto toCreditHistoryResponseDto(CBHistory cbHistory, BigDecimal creditHistoryIndicator);

    @Mapping(target = "id", source = "cbHistory.id")
    @Mapping(target = "clientId", source = "cbHistory.client.id")
    @Mapping(target = "cbHistory", expression = "java(BigDecimal.ZERO)")
    @Mapping(target = "message", constant = "Кредитная история отсутствует")
    CreditHistoryResponseDto toCreditHistoryResponseDto(CBHistory cbHistory);

}
