package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.dto.request.FinancialDataRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.FinancialDataResponseDto;
import java.math.BigDecimal;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FinancialDataMapper {

    @Mapping(target = "clientId", source = "financialDataRequestDto.clientId")
    @Mapping(target = "financialData", source = "financialData")
    @Mapping(target = "status", constant = "success")
    @Mapping(target = "message", constant = "История операций по счетам рассчитана и сохранена в базе данных")
    FinancialDataResponseDto toFinancialDataResponseDto(FinancialDataRequestDto financialDataRequestDto,
                                                        BigDecimal financialData);

}
