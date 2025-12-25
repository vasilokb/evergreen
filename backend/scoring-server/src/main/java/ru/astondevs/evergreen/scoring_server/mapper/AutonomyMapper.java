package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.dto.response.AutonomyResponseDto;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AutonomyMapper {

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "autonomy")
    AutonomyResponseDto toAutonomyResponseDto(FinancialReport financialReport);

}
