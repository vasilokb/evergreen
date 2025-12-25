package ru.astondevs.evergreen.scoring_server.dto.response;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record LiquidityResponseDto(

        String clientId,

        BigDecimal liquidity
) {

}
