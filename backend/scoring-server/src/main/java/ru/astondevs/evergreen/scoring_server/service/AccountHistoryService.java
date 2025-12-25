package ru.astondevs.evergreen.scoring_server.service;

import ru.astondevs.evergreen.scoring_server.dto.response.AccountHistoryResponseDto;
import java.util.UUID;

public interface AccountHistoryService {

    AccountHistoryResponseDto getAccountHistory(UUID clientId);

}
