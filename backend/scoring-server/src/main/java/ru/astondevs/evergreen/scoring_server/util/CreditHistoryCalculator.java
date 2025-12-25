package ru.astondevs.evergreen.scoring_server.util;

import ru.astondevs.evergreen.scoring_server.dto.response.BkiResponseDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

public class CreditHistoryCalculator {

    private static final BigDecimal LOW_DEBT_TO_INCOME_RATIO_THRESHOLD = new BigDecimal("30");

    private static final BigDecimal HIGH_DEBT_TO_INCOME_RATIO_THRESHOLD = new BigDecimal("50");

    private static final BigDecimal LOW_TOTAL_DEBT_THRESHOLD = new BigDecimal("500000");

    private static final BigDecimal HIGH_TOTAL_DEBT_THRESHOLD = new BigDecimal("1000000");

    private static final int SHORT_TERM_MONTHS_THRESHOLD = 36;

    private static final int MEDIUM_TERM_MONTHS_THRESHOLD = 60;

    private static final BigDecimal SCORE_MULTIPLIER = new BigDecimal("0.05");

    private static final BigDecimal CLIENTS_WITH_CREDIT_HISTORY_COEFFICIENT = BigDecimal.valueOf(1.2);

    public static Integer calculateOpenLoans(BkiResponseDto bkiResponseDto) {
        if (bkiResponseDto.activeCredits() == null || bkiResponseDto.activeCredits().creditList() == null) {
            return 0;
        }

        return bkiResponseDto.activeCredits().creditList().size();
    }

    public static BigDecimal calculateTotalDebt(BkiResponseDto bkiResponseDto) {
        if (bkiResponseDto.activeCredits() == null || bkiResponseDto.activeCredits().creditList() == null) {
            return BigDecimal.ZERO;
        }

        return bkiResponseDto.activeCredits().creditList().stream()
                .map(BkiResponseDto.Credit::amountRemaining)
                .filter(Objects::nonNull)
                .map(BigDecimal::valueOf)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static Boolean calculateOverdue(BkiResponseDto bkiResponseDto) {
        if (bkiResponseDto.activeCredits() == null || bkiResponseDto.activeCredits().creditList() == null) {
            return false;
        }

        return bkiResponseDto.activeCredits().creditList().stream()
                .map(BkiResponseDto.Credit::overdue)
                .filter(Objects::nonNull)
                .map(BkiResponseDto.Overdue::overdueDays)
                .anyMatch(days -> days != null && days > 0);
    }

    public static LocalDate calculateAverageLoanTerm(BkiResponseDto bkiResponseDto) {
        if (bkiResponseDto.closedCredits() == null || bkiResponseDto.closedCredits().creditList() == null
                || bkiResponseDto.closedCredits().creditList().isEmpty()) {
            return null;
        }

        long avgDays = (long)Math.ceil(
                bkiResponseDto.closedCredits().creditList().stream()
                        .filter(c -> c.startDate() != null && c.closeDate() != null)
                        .mapToLong(c -> ChronoUnit.DAYS.between(c.startDate(), c.closeDate()))
                        .average()
                        .orElse(0.0)
        );

        return LocalDate.of(0, 1, 1).plusDays(avgDays);
    }

    public static BigDecimal calculateDebtIncomeRatio(BigDecimal totalDept, BigDecimal profit) {
        if (profit == null || profit.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return totalDept.divide(profit, 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal calculateCreditHistoryIndicator(Integer openLoans, BigDecimal totalDebt, Boolean overdue,
                                                             LocalDate averageLoanTerm, BigDecimal debtIncomeRatio) {
        int score = 0;
        score += evaluateOpenLoans(openLoans);
        score += overdue ? -20 : 30;
        score += evaluateDebtToIncomeRatio(debtIncomeRatio);
        score += evaluateTotalDebt(totalDebt);
        score += evaluateAverageLoanTerm(averageLoanTerm);

        return new BigDecimal(score).multiply(SCORE_MULTIPLIER);
    }

    private static int evaluateOpenLoans(int openLoans) {
        if (openLoans < 3) return 20;
        if (openLoans > 5) return -10;

        return 10;
    }

    private static int evaluateDebtToIncomeRatio(BigDecimal debtIncomeRatio) {
        if (debtIncomeRatio.compareTo(LOW_DEBT_TO_INCOME_RATIO_THRESHOLD) < 0) return 20;
        if (debtIncomeRatio.compareTo(HIGH_DEBT_TO_INCOME_RATIO_THRESHOLD) < 0) return 10;

        return -10;
    }

    private static int evaluateTotalDebt(BigDecimal totalDebt) {
        if (totalDebt.compareTo(LOW_TOTAL_DEBT_THRESHOLD) < 0) return 20;
        if (totalDebt.compareTo(HIGH_TOTAL_DEBT_THRESHOLD) < 0) return 10;

        return -10;
    }

    private static int evaluateAverageLoanTerm(LocalDate averageLoanTerm) {
        if (averageLoanTerm == null) {
            return -10;
        }

        long totalMonths = averageLoanTerm.getYear() * 12L + averageLoanTerm.getMonthValue();

        if (totalMonths < SHORT_TERM_MONTHS_THRESHOLD) return 20;
        if (totalMonths < MEDIUM_TERM_MONTHS_THRESHOLD) return 10;

        return -10;
    }

    public static Integer calculateTotalClosedLoans(BkiResponseDto bkiResponseDto) {

        if (bkiResponseDto.closedCredits() == null || bkiResponseDto.closedCredits().creditList() == null) {
            return 0;
        }
        return bkiResponseDto.closedCredits().creditList().size();
    }

    public static BigDecimal calculateEarlyRepayment(BkiResponseDto bkiResponseDto) {

        if (bkiResponseDto.closedCredits() == null || bkiResponseDto.closedCredits().creditList() == null
                || bkiResponseDto.closedCredits().creditList().isEmpty()) {
            return BigDecimal.ONE;
        }
        return CLIENTS_WITH_CREDIT_HISTORY_COEFFICIENT;
    }

    public static BigDecimal calculateOverdueDebtRatio(BkiResponseDto bkiResponseDto) {

        Boolean hasOverdue = calculateOverdue(bkiResponseDto);
        return hasOverdue ? BigDecimal.valueOf(0.1) : BigDecimal.ZERO;
    }

}
