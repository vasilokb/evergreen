package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.dto.response.ProfitabilityResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.TurnoverResponseDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FinancialReportMapper {

    @Mapping(target = "profitability")
    ProfitabilityResponseDto toProfitabilityResponseDto(FinancialReport financialReport);

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "turnover")
    TurnoverResponseDto toTurnoverResponseDto(FinancialReport financialReport);

}
