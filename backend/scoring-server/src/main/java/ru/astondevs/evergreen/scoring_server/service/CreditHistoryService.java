package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.request.CreditHistoryRequestDto;
import ru.astondevs.evergreen.scoring_server.dto.response.CreditHistoryResponseDto;

public interface CreditHistoryService {

    CreditHistoryResponseDto getCreditHistory (CreditHistoryRequestDto creditHistoryRequestDto);

}
