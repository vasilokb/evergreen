package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.response.CalculateScorePointResponseDto;

import java.util.UUID;

public interface CalculateScorePointService {

    CalculateScorePointResponseDto calculateScorePoint(UUID clientId);

}
