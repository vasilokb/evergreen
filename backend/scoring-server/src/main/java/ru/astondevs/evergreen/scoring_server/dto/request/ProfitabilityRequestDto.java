package ru.astondevs.evergreen.scoring_server.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import java.util.UUID;

@Builder
public record ProfitabilityRequestDto(
        @NotNull(message = "Поле Id не должно быть пустым")
        @JsonProperty("id")
        UUID clientId,
        @NotBlank(message = "Чистая прибыль обязательна для ввода")
        @JsonProperty("profit")
        String profit,
        @NotBlank(message = "Среднегодовая стоимость активов обязательна для ввода")
        @JsonProperty("average_value")
        String averageValue
){}
