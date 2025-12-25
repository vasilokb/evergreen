package aston.lab.currentaccount.data.model;

import aston.lab.currentaccount.data.constant.StatusTransaction;
import aston.lab.currentaccount.data.constant.TypeTransaction;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.UuidGenerator;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "transaction_account")
public class TransactionAccount {

    @Id
    @Column(name = "transaction_id")
    @GeneratedValue
    @UuidGenerator
    private UUID transactionsId;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curr_acc_id", nullable = false)
    private BankAccount bankAccount;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_order_id", nullable = false)
    private PaymentOrder paymentOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_transaction", nullable = false)
    private TypeTransaction typeTransactions;

    @Column(name = "amount_transaction", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountTransactions;

    @Column(name = "date_transaction", nullable = false)
    private OffsetDateTime dateTransactions;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusTransaction status;

    @Column(name = "description", length = 100)
    private String description;

}
