package ru.astondevs.evergreen.scoring_server.util;

import org.springframework.stereotype.Component;
import ru.astondevs.evergreen.scoring_server.data.model.FinancialReport;
import ru.astondevs.evergreen.scoring_server.dto.request.FinancialDataRequestDto;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class FinancialDataCalculator {

    private static final BigDecimal LIQUIDITY_WEIGHT = BigDecimal.valueOf(0.15);
    private static final BigDecimal AUTONOMY_WEIGHT = BigDecimal.valueOf(0.2);
    private static final BigDecimal PROFITABILITY_WEIGHT = BigDecimal.valueOf(0.1);
    private static final BigDecimal TURNOVER_WEIGHT = BigDecimal.valueOf(0.15);
    private static final BigDecimal REVENUE_WEIGHT = BigDecimal.valueOf(0.1);
    private static final BigDecimal PROFIT_BEFORE_TAX_WEIGHT = BigDecimal.valueOf(0.1);
    private static final BigDecimal NET_PROFIT_WEIGHT = BigDecimal.valueOf(0.15);

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    public BigDecimal calculate(FinancialReport financialReport, FinancialDataRequestDto financialDataRequestDto) {
        BigDecimal result = LIQUIDITY_WEIGHT.multiply(financialReport.getLiquidity())
                .add(AUTONOMY_WEIGHT.multiply(financialReport.getAutonomy()))
                .add(PROFITABILITY_WEIGHT.multiply(financialReport.getProfitability()))
                .add(TURNOVER_WEIGHT.multiply(financialReport.getTurnover()))
                .add(REVENUE_WEIGHT.multiply(log(BigDecimal.ONE.add(financialDataRequestDto.revenue()))))
                .add(PROFIT_BEFORE_TAX_WEIGHT.multiply(log(BigDecimal.ONE.add(financialDataRequestDto.profit_before_tax()))))
                .add(NET_PROFIT_WEIGHT.multiply(log(BigDecimal.ONE.add(financialDataRequestDto.profit()))));

        return result.setScale(SCALE, ROUNDING);
    }

    private static BigDecimal log(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Значение для логарифма должно быть положительным: " + value);
        }
        return BigDecimal.valueOf(Math.log(value.doubleValue())).setScale(SCALE, ROUNDING);
    }

}
