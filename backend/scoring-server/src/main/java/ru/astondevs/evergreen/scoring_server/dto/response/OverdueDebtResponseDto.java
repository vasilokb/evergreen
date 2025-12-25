package ru.astondevs.evergreen.scoring_server.dto.response;

import lombok.Builder;

@Builder
public record OverdueDebtResponseDto(
    String overdue_debt
) {}
