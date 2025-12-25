package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.response.ScoreHistoryResponseDto;
import java.util.List;
import java.util.UUID;

public interface ScoreHistoryService {

    List<ScoreHistoryResponseDto> getScoreHistory(UUID clientId);

}
