package ru.astondevs.evergreen.scoring_server.dto.response;

import lombok.Builder;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
public record CalculateScorePointResponseDto(
    UUID clientId,
    LocalDateTime date,
    Integer scorePoint,
    String message
) {}
