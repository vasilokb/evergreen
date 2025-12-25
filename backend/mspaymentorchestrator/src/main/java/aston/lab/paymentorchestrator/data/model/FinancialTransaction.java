package aston.lab.paymentorchestrator.data.model;

import aston.lab.paymentorchestrator.data.constant.StatusTransaction;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.springframework.data.annotation.CreatedDate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "financial_transaction")
public class FinancialTransaction {

    @Id
    @GeneratedValue
    @UuidGenerator
    @EqualsAndHashCode.Include
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", referencedColumnName = "id")
    private PaymentOrder paymentOrder;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "status", nullable = false)
    private StatusTransaction status = StatusTransaction.NEW;

    @Column(length = 20)
    private String debitAccount;

    @Column(length = 20)
    private String creditAccount;

    @NotNull
    private BigDecimal amount;

    @Column(updatable = false, insertable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    private Integer retryCount;

    private LocalDateTime lastRetryAt;

    private Integer retryInterval;

    private boolean maxRetryExceeded;

}
