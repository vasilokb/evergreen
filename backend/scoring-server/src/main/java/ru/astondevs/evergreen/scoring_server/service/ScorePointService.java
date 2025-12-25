package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.response.ScorePointResponseDto;

import java.util.UUID;

public interface ScorePointService {

    ScorePointResponseDto getScorePoint(UUID clientId);

}
