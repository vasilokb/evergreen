package ru.astondevs.evergreen.scoring_server.dto;

import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReportDate;

public record LiquidityBundleDto(

        FinancialReport financialReport,

        FinancialReportDate financialReportDate
) {

}
