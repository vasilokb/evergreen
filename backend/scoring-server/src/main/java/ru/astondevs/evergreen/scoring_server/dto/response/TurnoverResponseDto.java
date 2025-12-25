package ru.astondevs.evergreen.scoring_server.dto.response;

import lombok.Builder;

@Builder
public record TurnoverResponseDto(
        String clientId,
        String turnover
) {}
