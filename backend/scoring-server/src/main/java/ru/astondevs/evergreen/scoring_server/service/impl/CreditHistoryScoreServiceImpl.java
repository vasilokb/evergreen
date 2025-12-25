package ru.astondevs.evergreen.scoring_server.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.astondevs.evergreen.scoring_server.data.model.CreditHistory;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.CreditHistoryRepository;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryScoreResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.CreditHistoryScoreMapper;
import ru.astondevs.evergreen.scoring_server.service.CreditHistoryScoreService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreditHistoryScoreServiceImpl implements CreditHistoryScoreService {

    private final CreditHistoryRepository creditHistoryRepository;
    private final ScoreRepository scoreRepository;
    private final CreditHistoryScoreMapper creditHistoryScoreMapper;

    private static final BigDecimal RATIO_FOR_TOTAL_LOANS = new BigDecimal("0.4");
    private static final BigDecimal RATIO_FOR_EARLY_REPAYMENT = new BigDecimal("0.3");
    private static final BigDecimal RATIO_FOR_OVERDUE_DEBT = new BigDecimal("0.3");

    @Override
    public CreditHistoryScoreResponseDto calculateCreditHistoryScore(UUID clientId) {
        CreditHistory creditHistory = creditHistoryRepository.findByClientId(clientId).
                orElseThrow(() -> new ResourceNotFoundException("Данные не найдены"));
        Score score = scoreRepository.findByClientId(clientId).
                orElseThrow(() -> new ResourceNotFoundException("Данные не найдены"));
        score.setCreditHistory(calculateCreditHistoryScore(BigDecimal.valueOf(creditHistory.getTotalLoans()),
                creditHistory.getEarlyRepayment(), creditHistory.getOverdueDebt()));

        return creditHistoryScoreMapper.toCreditHistoryScoreResponseDto(scoreRepository.save(score));
    }

    private BigDecimal calculateCreditHistoryScore(BigDecimal totalLoans, BigDecimal earlyRepayment,
                                                   BigDecimal overdueDebt) {
        BigDecimal part1 = totalLoans.multiply(RATIO_FOR_TOTAL_LOANS);
        BigDecimal part2 = earlyRepayment.multiply(RATIO_FOR_EARLY_REPAYMENT);
        BigDecimal part3 = overdueDebt.multiply(RATIO_FOR_OVERDUE_DEBT);

        return part1.add(part2).add(part3).setScale(2, RoundingMode.HALF_UP);
    }

}
