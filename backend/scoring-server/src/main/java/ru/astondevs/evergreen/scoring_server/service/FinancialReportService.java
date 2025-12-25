package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.request.ProfitabilityRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.request.TurnoverRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.ProfitabilityResponseDto;
import ru.astondevs.evergreen.scoring_server.dto.response.TurnoverResponseDto;

public interface FinancialReportService {

    ProfitabilityResponseDto calculateProfitability(ProfitabilityRequestDto profitabilityRequestDTO);

    TurnoverResponseDto calculateTurnover(TurnoverRequestDto turnoverRequestDto);

}
