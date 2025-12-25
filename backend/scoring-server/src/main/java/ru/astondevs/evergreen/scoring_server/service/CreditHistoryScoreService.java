package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryScoreResponseDto;

import java.util.UUID;

public interface CreditHistoryScoreService {

    CreditHistoryScoreResponseDto calculateCreditHistoryScore(UUID clientId);

}
