package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.astondevs.evergreen.scoring_server.data.model.ScoreHistory;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreHistoryRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.ScoreHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ScoreHistoryException;
import ru.astondevs.evergreen.scoring_server.mapper.ScoreHistoryMapper;
import ru.astondevs.evergreen.scoring_server.service.ScoreHistoryService;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScoreHistoryServiceImpl implements ScoreHistoryService {

    private final ScoreHistoryRepository scoreHistoryRepository;
    private final ScoreHistoryMapper scoreHistoryMapper;

    @Override
    public List<ScoreHistoryResponseDto> getScoreHistory(UUID clientId) {
        List<ScoreHistory> scoreHistories = scoreHistoryRepository.findByClientId(clientId);
        if (scoreHistories.isEmpty()) throw new ScoreHistoryException("Данные об изменении скор-рейтинга отсутствуют");
        return scoreHistories.stream().map(scoreHistoryMapper::toDto).toList();
    }

}
