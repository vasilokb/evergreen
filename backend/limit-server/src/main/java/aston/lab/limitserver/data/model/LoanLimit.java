package aston.lab.limitserver.data.model;

import aston.lab.limitserver.data.constant.DecisionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Data
@Table(name = "loan_limit")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanLimit {

    /**
     * Id записи о лимите
     */
    @Id
    @Column(name = "id")
    @GeneratedValue
    @UuidGenerator
    private UUID limitId;

    /**
     * Id заявки на кредит
     */
    @Column(name = "loan_request_id", nullable = false)
    private UUID loanRequestId;

    /**
     * Одобренная сумма, например: 10 000 000
     */
    @Column(name = "approved_amount", precision = 15, scale = 2)
    @PositiveOrZero
    private BigDecimal approvedAmount;

    /**
     * Одобренный срок кредита в месяцах (от 12 до 120)
     */
    @Column(name = "approved_term_months", precision = 4)
    private int approvedTermMonths;

    /**
     * Одобренная процентная ставка (больше 0)
     */
    @Column(name = "approved_rate", precision = 5, scale = 2)
    @PositiveOrZero
    private BigDecimal approvedRate;

    /**
     * Остаток по лимиту
     */
    @Column(name = "remaining_amount", precision = 15, scale = 2)
    @PositiveOrZero
    private BigDecimal remainingAmount;

    /**
     * Дата, до которой действует одобренное решение
     */
    @Column(name = "decision_valid_until")
    private OffsetDateTime decisionValidUntil;

    /**
     * Id менеджера, принявшего решение
     */
    @Column(name = "manager_id", nullable = false)
    private UUID managerId;

    /**
     * Дата принятия решения
     */
    @Column(name = "decision_date")
    private OffsetDateTime decisionDate;

    /**
     * Статус:  Approved, Pre_Approved, Rejected
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "decision_status", nullable = false)
    private DecisionStatus decisionStatus;
}
