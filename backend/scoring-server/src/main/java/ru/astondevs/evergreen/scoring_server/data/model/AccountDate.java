package ru.astondevs.evergreen.scoring_server.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "account_date")
public class AccountDate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "account_history_id", nullable = false)
    private AccountHistory accountHistory;

    @Column(name = "balance_end_day", precision = 20, scale = 2)
    private BigDecimal balanceEndDay;

    @Column(name = "incoming_amount", precision = 20, scale = 2)
    private BigDecimal incomingAmount;

    @Column(name = "expense_amount", precision = 20, scale = 2)
    private BigDecimal expenseAmount;

    @Column(name = "count_day_receipt", nullable = false)
    private Integer countDayReceipt;

}
