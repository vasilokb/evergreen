package ru.astondevs.evergreen.scoring_server.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.astondevs.evergreen.scoring_server.dto.response.LiquidityResponseDto;
import java.math.BigDecimal;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LiquidityMapper {

    @Mapping(target = "clientId", source = "clientId")
    @Mapping(target = "liquidity", source = "liquidity")
    LiquidityResponseDto toLiquidityResponseDto(UUID clientId, BigDecimal liquidity);

}
