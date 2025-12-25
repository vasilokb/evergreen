package ru.astondevs.evergreen.scoring_server.dto.response;

import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record AccountHistoryResponseDto(

        UUID clientId,

        BigDecimal accountHistory,

        String status,

        String message
) {

}
