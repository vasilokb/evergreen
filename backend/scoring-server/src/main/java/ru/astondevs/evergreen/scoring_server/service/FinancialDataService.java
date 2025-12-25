package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.request.FinancialDataRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.FinancialDataResponseDto;

public interface FinancialDataService {

    FinancialDataResponseDto getFinancialData(FinancialDataRequestDto financialDataRequestDto);

}
