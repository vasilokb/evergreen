package aston.lab.currentaccount.data.repository;

import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.data.model.BankAccount;
import aston.lab.currentaccount.data.model.ClosureReason;
import aston.lab.currentaccount.data.projection.AccountDetailsForStatementProjection;
import aston.lab.currentaccount.data.projection.ActiveClientAccountInfoProjection;
import aston.lab.currentaccount.data.projection.ClientAccountInfoProjection;
import aston.lab.currentaccount.util.EntityUtils.BankAccountFields;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, UUID>, JpaSpecificationExecutor<BankAccount> {

    @NotNull
    @Override
    @EntityGraph(attributePaths = {BankAccountFields.CLIENT_ACCOUNT})
    Page<BankAccount> findAll(@NotNull Specification<BankAccount> spec, @NotNull Pageable pageable);

    @Query(value = "SELECT nextval('account_seq')", nativeQuery = true)
    Integer getNextValueAccountSeq();

    @Query("SELECT " +
            "ba.clientAccount.clientId as clientId, " +
            "ba.bankDetails.bic as bic, " +
            "ba.bankDetails.swiftCode as swiftCode " +
            "FROM BankAccount ba " +
            "WHERE ba.currAccId = :curAccId")
    Optional<ClientAccountInfoProjection> findClientAccountInfoByCurAccId(@Param("curAccId") UUID curAccId);

    @Modifying
    @Query("UPDATE BankAccount b SET b.status = :status WHERE b.currAccId = :id")
    int updateBankAccountStatus(@Param("id") UUID id, @Param("status") Status status);

    @Modifying
    @Query("UPDATE BankAccount b SET b.closureReason = :closureReason WHERE b.currAccId = :id")
    int updateBankAccountClosureReasonId(@Param("id") UUID id, @Param("closureReason") ClosureReason closureReason);

    @EntityGraph(attributePaths = {BankAccountFields.CLIENT_ACCOUNT, BankAccountFields.CURRENCY})
    Optional<BankAccount> findWithClientAndCurrencyByCurrAccId(UUID currAccId);

    Optional<BankAccount> findWithCurrencyByCurrAccId(UUID currAccId);

    @Override
    boolean existsById(@NotNull UUID uuid);

    @Modifying
    @Query("UPDATE BankAccount ba SET ba.commissionRepaymentDate = :commissionRepaymentDate " +
            "WHERE ba.currAccId = :currAccId")
    int changeRepaymentDateById(@Param("commissionRepaymentDate") OffsetDateTime commissionRepaymentDate,
                                @Param("currAccId") UUID currAccId);


    @Query("SELECT " +
            "bd.bankName as bankName, " +
            "ba.accountNumber as accountNumber, " +
            "ba.typeAccount as typeAccount, " +
            "ca.nameClient as nameClient, " +
            "ca.innClient as innClient, " +
            "ba.balance as balance " +
            "FROM BankAccount ba " +
            "JOIN ba.bankDetails bd " +
            "JOIN ba.clientAccount ca " +
            "WHERE ba.accountNumber = :accountNumber")
    Optional<AccountDetailsForStatementProjection> findBankAccountDetailsForStatement(
            @Param("accountNumber") String accountNumber);

    Optional<BankAccount> findBankAccountByAccountNumber(String accountNumber);

    @Modifying
    @Query("UPDATE BankAccount ba SET ba.mainAccount = CASE WHEN ba.currAccId = :accountId THEN true ELSE false END" +
            " WHERE ba.clientAccount.clientId = :clientId")
    void setAsMainAccount(@Param("accountId") UUID accountId, @Param("clientId") UUID clientId);

    @Query("SELECT " +
            "ba.currAccId as currAccId, " +
            "ba.accountNumber as accountNumber, " +
            "ba.typeAccount as typeAccount, " +
            "ba.balance as balance, " +
            "ba.openDate as openDate " +
            "FROM BankAccount ba " +
            "WHERE ba.clientAccount.clientId = :clientId " +
            "AND ba.status = 'ACTIVE' " +
            "AND ba.mainAccount = FALSE")
    List<ActiveClientAccountInfoProjection> findActiveClientAccountInfoByClientId(@Param("clientId") UUID clientId);

}
