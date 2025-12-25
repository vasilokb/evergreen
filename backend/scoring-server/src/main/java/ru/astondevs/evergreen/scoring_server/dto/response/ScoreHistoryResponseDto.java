package ru.astondevs.evergreen.scoring_server.dto.response;

import java.time.LocalDate;

public record ScoreHistoryResponseDto(LocalDate scoreDate, Integer scorePoint) {
}
