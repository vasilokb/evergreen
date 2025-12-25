package aston.lab.currentaccount.data.repository;

import aston.lab.currentaccount.data.model.TransactionAccount;
import aston.lab.currentaccount.data.projection.TransactionStatementProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionAccountRepository extends JpaRepository<TransactionAccount, UUID> {

    @Query("SELECT " +
            "ta.typeTransactions as typeTransactions, " +
            "ta.amountTransactions as amountTransactions, " +
            "ta.dateTransactions as dateTransactions, " +
            "ta.status as status, " +
            "ta.description as description " +
            "FROM TransactionAccount ta " +
            "JOIN ta.bankAccount ba " +
            "WHERE ba.accountNumber = :accountNumber " +
            "AND ta.dateTransactions >= :dateFrom AND ta.dateTransactions < :dateTo")
    List<TransactionStatementProjection> findTransactionsForStatement(
            @Param("accountNumber") String accountNumber,
            @Param("dateFrom") OffsetDateTime dateFrom,
            @Param("dateTo") OffsetDateTime dateTo);

    boolean existsByBankAccount_CurrAccId(UUID CurrAccId);
}
