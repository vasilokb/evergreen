package ru.astondevs.evergreen.scoring_server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record TurnoverRequestDto(
        @NotNull(message = "Поле Id не должно быть пустым")
        @JsonProperty("id")
        UUID clientId,
        @NotNull(message = "Выручка обязательна для ввода")
        @DecimalMin(value = "0.0", inclusive = true)
        @Digits(integer = 10, fraction = 2)
        @JsonProperty("revenue")
        BigDecimal revenue,
        @NotNull(message = "Среднегодовая стоимость активов обязательна для ввода")
        @DecimalMin(value = "0.0", inclusive = true)
        @Digits(integer = 10, fraction = 2)
        @JsonProperty("average_value")
        BigDecimal averageValue
) {}
