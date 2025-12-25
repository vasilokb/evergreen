package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.response.AvgDailyTurnoverResponseDto;

import java.util.UUID;

public interface AvgDailyTurnoverService {

    AvgDailyTurnoverResponseDto calculateAvgDailyTurnover(UUID clientId);

}
