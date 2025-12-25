package ru.astondevs.evergreen.scoring_server.dto.request;

import java.math.BigDecimal;

public record DataForDailyTurnoverRequestDto(
        BigDecimal totalIncoming,
        BigDecimal totalExpense,
        Long daysWithOperations
) {}
