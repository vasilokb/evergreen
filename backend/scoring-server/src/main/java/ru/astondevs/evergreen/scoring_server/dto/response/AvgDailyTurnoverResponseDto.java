package ru.astondevs.evergreen.scoring_server.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record AvgDailyTurnoverResponseDto(
        UUID clientId,
        String averageDailyTurnover,
        String status,
        String message
) {}
