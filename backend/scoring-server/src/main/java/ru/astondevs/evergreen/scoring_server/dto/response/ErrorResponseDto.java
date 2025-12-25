package ru.astondevs.evergreen.scoring_server.dto.response;

import java.time.LocalDateTime;

public record ErrorResponseDto(
        String error,
        String code,
        String details,
        LocalDateTime timestamp
) {

}
