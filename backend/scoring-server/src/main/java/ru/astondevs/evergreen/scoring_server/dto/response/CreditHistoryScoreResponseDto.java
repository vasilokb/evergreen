package ru.astondevs.evergreen.scoring_server.dto.response;

import lombok.Builder;
import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record CreditHistoryScoreResponseDto(
        UUID clientId,
        BigDecimal creditHistory,
        String status,
        String message
) {}
