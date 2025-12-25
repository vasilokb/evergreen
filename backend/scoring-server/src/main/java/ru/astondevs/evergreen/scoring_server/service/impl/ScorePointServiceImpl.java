package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.ScorePointResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.ScorePointMapper;
import ru.astondevs.evergreen.scoring_server.service.ScorePointService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScorePointServiceImpl implements ScorePointService {

    private final ScoreRepository scoreRepository;
    private final ScorePointMapper scorePointMapper;

    @Override
    public ScorePointResponseDto getScorePoint(UUID clientId) {
        Score score = scoreRepository.findByClientId(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент с таким ID не найден"));
        return scorePointMapper.toScorePointResponseDto(score);
    }

}
