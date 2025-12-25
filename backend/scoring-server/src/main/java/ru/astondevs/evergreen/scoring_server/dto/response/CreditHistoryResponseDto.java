package ru.astondevs.evergreen.scoring_server.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record CreditHistoryResponseDto(

        UUID id,

        UUID clientId,

        BigDecimal cbHistory,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        String message
) {

}
