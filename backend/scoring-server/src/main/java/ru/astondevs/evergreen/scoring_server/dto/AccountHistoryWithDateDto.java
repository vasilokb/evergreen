package ru.astondevs.evergreen.scoring_server.dto;

import ru.astondevs.evergreen.scoring_server.data.model.AccountDate;
import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;

public record AccountHistoryWithDateDto(

        AccountHistory accountHistory,

        AccountDate accountDate
) {

}
