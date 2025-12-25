package ru.astondevs.evergreen.scoring_server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record AutonomyRequestDto(
        @NotNull
        UUID clientId,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = true)
        @Digits(integer = 10, fraction = 2)
        BigDecimal equity,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 10, fraction = 2)
        @JsonProperty("balance_currency")
        BigDecimal balanceCurrency) {

}
