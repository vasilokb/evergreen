package ru.astondevs.evergreen.scoring_server.data.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.GenerationType;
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
@Table(name = "financial_report")
public class FinancialReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "liquidity", precision = 20, scale = 4)
    private BigDecimal liquidity;

    @Column(name = "autonomy", precision = 20, scale = 4)
    private BigDecimal autonomy;

    @Column(name = "profitability", precision = 20, scale = 4)
    private BigDecimal profitability;

    @Column(name = "turnover", precision = 20, scale = 4)
    private BigDecimal turnover;

    @OneToOne(mappedBy = "financialReport")
    private FinancialReportDate financialReportsDate;

}
