package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.PreliminaryDecisionNotificationResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.PreliminaryDecisionNotificationMapper;
import ru.astondevs.evergreen.scoring_server.service.PreliminaryDecisionNotificationService;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PreliminaryDecisionNotificationServiceImpl implements PreliminaryDecisionNotificationService {

    private final ScoreRepository scoreRepository;

    private final PreliminaryDecisionNotificationMapper preliminaryDecisionNotificationMapper;

    @Override
    @Transactional(readOnly = true)
    public PreliminaryDecisionNotificationResponseDto getPreliminaryDecisionNotification(UUID clientId) {

        Score score = scoreRepository.findByClientId(clientId).orElseThrow(() ->
                new ResourceNotFoundException("Не найден Score для клиента с clientId = " + clientId));

        return preliminaryDecisionNotificationMapper.toPreliminaryDecisionNotificationResponseDto(score.getId(),
                score.getScorePoint());
    }

}
