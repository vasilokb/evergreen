package ru.astondevs.evergreen.scoring_server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record FinancialDataRequestDto(

        @NotNull(message = "Поле clientId не должно быть пустым")
        @JsonProperty("clientID")
        UUID clientId,

        @NotNull(message = "Поле revenue не должно быть пустым")
        @DecimalMin(value = "0.0")
        @JsonProperty("revenue")
        BigDecimal revenue,

        @NotNull(message = "Поле profit_before_tax не должно быть пустым")
        @DecimalMin(value = "0.0")
        @JsonProperty("profit_before_tax")
        BigDecimal profit_before_tax,

        @NotNull(message = "Поле profit не должно быть пустым")
        @DecimalMin(value = "0.0")
        @JsonProperty("profit")
        BigDecimal profit

) {

}
