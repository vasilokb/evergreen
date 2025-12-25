package ru.astondevs.evergreen.scoring_server.service.impl;

import jakarta.persistence.Tuple;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;
import ru.astondevs.evergreen.scoring_server.data.model.Score;
import ru.astondevs.evergreen.scoring_server.data.repository.ScoreRepository;
import ru.astondevs.evergreen.scoring_server.dto.response.AccountHistoryResponseDto;
import ru.astondevs.evergreen.scoring_server.exception.ResourceNotFoundException;
import ru.astondevs.evergreen.scoring_server.mapper.AccountHistoryMapper;
import ru.astondevs.evergreen.scoring_server.service.AccountHistoryService;
import ru.astondevs.evergreen.scoring_server.util.AccountHistoryCalculator;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@AllArgsConstructor
public class AccountHistoryServiceImpl implements AccountHistoryService {

    private final ScoreRepository scoreRepository;
    private final AccountHistoryMapper accountHistoryMapper;

    @Override
    @Transactional
    public AccountHistoryResponseDto getAccountHistory(UUID clientId) {

        List<Tuple> scoreWithAccountHistories = scoreRepository.findScoreWithAccountHistories(clientId);
        if (scoreWithAccountHistories == null || scoreWithAccountHistories.isEmpty()) {
            throw new ResourceNotFoundException("Не найден Score для клиента с clientId = " + clientId);
        }

        Score score = scoreWithAccountHistories.get(0).get("Score", Score.class);
        List<AccountHistory> accountHistories = scoreWithAccountHistories.stream()
                .map(row -> row.get("AccountHistory", AccountHistory.class))
                .filter(Objects::nonNull)
                .toList();
        if (accountHistories.isEmpty()) {
            throw new ResourceNotFoundException("Не найдены AccountHistory для клиента с clientId = " + clientId);
        }

        BigDecimal result = AccountHistoryCalculator.calculate(accountHistories);

        score.setAccountHistory(result);

        return accountHistoryMapper.toAccountHistoryResponseDto(clientId, result);
    }

}
