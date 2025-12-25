package aston.lab.limitserver.data.repository;

import aston.lab.limitserver.data.model.LoanLimit;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanLimitRepository extends JpaRepository<LoanLimit, UUID> {

    @NotNull
    List<LoanLimit> findAllByLoanRequestIdIn(@NotNull Collection<UUID> loanRequestId);

    @NotNull
    Optional<LoanLimit> findByLoanRequestId(@NotNull UUID loanRequestId);

    @Query(
            "select l.loanRequestId from LoanLimit l where l.decisionValidUntil between :startTime and :endTime and l.decisionStatus='APPROVED'")
    List<UUID> findAllByDecisionValidUntilLessThan(
            @Param("startTime") OffsetDateTime start, @Param("endTime") OffsetDateTime end);

    @Modifying
    @Query("UPDATE LoanLimit l SET l.approvedAmount = 0 WHERE l.loanRequestId = :loanRequestId")
    int updateApprovedAmountToZero(@Param("loanRequestId") UUID loanRequestId);

    @Modifying
    @Query("UPDATE LoanLimit l SET l.approvedTermMonths = 0 WHERE l.loanRequestId = :loanRequestId")
    int updateApprovedTermMonthsToZero(@Param("loanRequestId") UUID loanRequestId);

    @Modifying
    @Query("UPDATE LoanLimit l SET l.approvedRate = null WHERE l.loanRequestId = :loanRequestId")
    int updateApprovedRateToZero(@Param("loanRequestId") UUID loanRequestId);

    @Query(
            value =
                    """
        SELECT * FROM loan_limit
        WHERE decision_valid_until::date = (CURRENT_DATE + INTERVAL '7 days')::date
        AND decision_status = 'APPROVED'
        """,
            nativeQuery = true)
    List<LoanLimit> findAllApprovedDecisionExpiringInSevenDays();

    @Modifying
    @Query(
            "UPDATE LoanLimit l SET l.remainingAmount = l.remainingAmount + :requestAmount WHERE l.loanRequestId = "
                    + ":loanRequestId")
    int rollbackRemainingAmount(
            @Param("loanRequestId") UUID loanRequestId,
            @Param("requestAmount") BigDecimal requestAmount);
}
