package ru.astondevs.evergreen.scoring_server.dto;

import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReportDate;
import ru.astondevs.evergreen.scoring_server.data.model.Score;

public record FinancialDataBundleDto(

        FinancialReport financialReport,

        FinancialReportDate financialReportDate,

        Score score
) {

}
