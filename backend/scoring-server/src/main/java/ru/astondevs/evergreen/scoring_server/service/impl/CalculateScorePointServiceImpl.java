package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.CalculateScorePointResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.CalculateScorePointMapper;
import ru.astondevs.evergreen.scoring_server.service.CalculateScorePointService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CalculateScorePointServiceImpl implements CalculateScorePointService {

    private final ScoreRepository scoreRepository;
    private final CalculateScorePointMapper calculateScorePointMapper;

    @Override
    public CalculateScorePointResponseDto calculateScorePoint(UUID clientId) {
        Score score = scoreRepository.findByClientId(clientId).
                orElseThrow(() -> new ResourceNotFoundException("Данные не найдены"));
        score.setScorePoint(calculateScorePoint(score.getAccountHistory(), score.getCreditHistory(),
                score.getFinancialReport(), score.getCbHistory()));

        return score.getCbHistory().compareTo(BigDecimal.ZERO) == 0 ?
                calculateScorePointMapper.toAnotherCalculateScorePointResponseDto(scoreRepository.save(score)) :
                calculateScorePointMapper.toCalculateScorePointResponseDto(scoreRepository.save(score));
    }

    private Integer calculateScorePoint(BigDecimal accountHistory, BigDecimal creditHistory,
                                        BigDecimal financialReport, BigDecimal cbHistory) {
        BigDecimal part1 = accountHistory.multiply(BigDecimal.valueOf(0.3));
        BigDecimal part2 = creditHistory.multiply(BigDecimal.valueOf(0.25));
        BigDecimal part3 = financialReport.multiply(BigDecimal.valueOf(0.15));
        BigDecimal part4 = cbHistory.multiply(BigDecimal.valueOf(0.05));

        return part1.add(part2).add(part3).add(part4).setScale(0, RoundingMode.HALF_UP).intValue();
    }

}
