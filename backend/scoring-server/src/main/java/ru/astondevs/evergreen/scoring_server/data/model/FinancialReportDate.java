package ru.astondevs.evergreen.scoring_server.data.model;

import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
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
@Table(name = "financial_report_date")
public class FinancialReportDate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "financial_report_id", nullable = false)
    private FinancialReport financialReport;

    @Column(name = "current_assets", precision = 20, scale = 2)
    private BigDecimal currentAssets;

    @Column(name = "current_liabilities", precision = 20, scale = 2)
    private BigDecimal currentLiabilities;

    @Column(name = "equity", precision = 20, scale = 2)
    private BigDecimal equity;

    @Column(name = "balance_currency", precision = 20, scale = 2)
    private BigDecimal balanceCurrency;

    @Column(name = "profit", precision = 20, scale = 2)
    private BigDecimal profit;

    @Column(name = "average_value", precision = 20, scale = 2)
    private BigDecimal averageValue;

    @Column(name = "revenue", precision = 20, scale = 2)
    private BigDecimal revenue;

    @Column(name = "profit_before_tax", precision = 20, scale = 2)
    private BigDecimal profitBeforeTax;

}
