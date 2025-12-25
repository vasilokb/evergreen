package ru.astondevs.evergreen.scoring_server.util;

import ru.astondevs.evergreen.scoring_server.data.model.AccountHistory;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class AccountHistoryCalculator {

    private static final BigDecimal BALANCE_WEIGHT = BigDecimal.valueOf(0.4);
    private static final BigDecimal CASH_FLOW_WEIGHT = BigDecimal.valueOf(0.3);
    private static final BigDecimal TURNOVER_WEIGHT = BigDecimal.valueOf(0.3);

    public static BigDecimal calculate(List<AccountHistory> accountHistories) {

        if (accountHistories == null || accountHistories.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totaBalanceAverage = accountHistories.stream()
                .map(AccountHistory::getBalanceAverage)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCashFlowRatio = accountHistories.stream()
                .map(AccountHistory::getCashFlowRatio)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalTurnoverAverage = accountHistories.stream()
                .map(AccountHistory::getTurnoverAverage)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totaBalanceAverage.multiply(BALANCE_WEIGHT)
                .add(totalCashFlowRatio.multiply(CASH_FLOW_WEIGHT))
                .add(totalTurnoverAverage.multiply(TURNOVER_WEIGHT));
    }

}
