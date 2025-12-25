package aston.lab.currentaccount.data.model;

import aston.lab.currentaccount.data.constant.Status;
import aston.lab.currentaccount.data.constant.TypeAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "bank_account")
public class BankAccount {

    @Id
    @UuidGenerator
    @Column(name = "curr_acc_id", nullable = false)
    private UUID currAccId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientAccount clientAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "code_currency", nullable = false)
    private Currency currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bank_details_id", nullable = false)
    private BankDetails bankDetails;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(name = "open_date", nullable = false)
    @Builder.Default
    private OffsetDateTime openDate = OffsetDateTime.now();

    @Column(name = "close_date")
    private OffsetDateTime closeDate;

    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    @PositiveOrZero
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_account", nullable = false)
    private TypeAccount typeAccount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.AWAITING_CONFIRMATION;

    @Column(name = "main_account", nullable = false)
    @Builder.Default
    private Boolean mainAccount = false;

    @Column(name = "service_fee_percent", nullable = false, precision = 5, scale = 2)
    @PositiveOrZero
    @Builder.Default
    private BigDecimal serviceFeePercent = new BigDecimal("0.01");

    @OneToMany(mappedBy = "bankAccount", fetch = FetchType.LAZY)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<TransactionAccount> transactions;

    /**
     * Причина закрытия счета
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "closure_reason_id")
    private ClosureReason closureReason;

    @Column(name = "debt", nullable = false)
    @Builder.Default
    private Boolean debt = false;

    @Column(name = "commission_repayment_date", nullable = false)
    private OffsetDateTime commissionRepaymentDate;

}
