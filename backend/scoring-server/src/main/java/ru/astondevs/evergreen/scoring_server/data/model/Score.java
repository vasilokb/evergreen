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
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "score")
public class Score {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", nullable = false)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @Column(name = "account_history", precision = 20, scale = 2)
    private BigDecimal accountHistory;

    @Column(name = "credit_history", precision = 20, scale = 2)
    private BigDecimal creditHistory;

    @Column(name = "financial_report", precision = 20, scale = 2)
    private BigDecimal financialReport;

    @Column(name = "cb_history", precision = 20, scale = 2)
    private BigDecimal cbHistory;

    @Column(name = "score_point", nullable = false)
    private Integer scorePoint;

    @Column(name = "score_date", nullable = false)
    private LocalDateTime scoreDate;

}
