package ru.astondevs.evergreen.scoring_server.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "account_history")
public class AccountHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "opening_date", nullable = false)
    private LocalDateTime openingDate;

    @Column(name = "closing_date", nullable = false)
    private LocalDateTime closingDate;

    @Column(name = "currency", nullable = false)
    private String currency;

    @Column(name = "cur_acc_id", nullable = false)
    private String curAccId;

    @Column(name = "balance_average", precision = 20, scale = 2)
    private BigDecimal balanceAverage;

    @Column(name = "cash_flow_ratio", precision = 5, scale = 4)
    private BigDecimal cashFlowRatio;

    @Column(name = "turnover_average", precision = 20, scale = 2)
    private BigDecimal turnoverAverage;

}
