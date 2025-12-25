package ru.astondevs.evergreen.scoring_server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record LiquidityRequestDto(

        @NotNull(message = "Поле clientId не должно быть пустым")
        @JsonProperty("clientId")
        UUID clientId,

        @NotNull(message = "Поле currentAssets не должно быть пустым")
        @JsonProperty("currentAssets")
        BigDecimal currentAssets,

        @NotNull(message = "Поле currentLiabilities не должно быть пустым")
        @JsonProperty("currentLiabilities")
        BigDecimal currentLiabilities
) {

}
