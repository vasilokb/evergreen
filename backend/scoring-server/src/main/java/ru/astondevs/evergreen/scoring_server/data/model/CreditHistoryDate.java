package ru.astondevs.evergreen.scoring_server.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "credit_history_date")
public class CreditHistoryDate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "credit_history_id", nullable = false)
    private CreditHistory creditHistory;

    @Column(name = "credit_number", nullable = false, unique = true)
    private String creditNumber;

    @Column(name = "loan_term", nullable = false)
    private Integer loanTerm;

    @Column(name = "real_loan_term", nullable = false)
    private Integer realLoanTerm;

    @Column(name = "overdue_amount", precision = 20, scale = 2)
    private BigDecimal overdueAmount;

    @Column(name = "total_debt", precision = 20, scale = 2)
    private BigDecimal totalDebt;

}
