package aston.lab.loanrequest.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Data
@Table(name = "sub_request")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubRequest {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID requestId;

    @Column(name = "sub_request_id", nullable = false)
    private String subRequestId;

    @ManyToOne
    @JoinColumn(name = "request_id", referencedColumnName = "request_id")
    private LoanRequest mainRequest;

    @Column(name = "taken_amount")
    private BigDecimal takenAmount;

    @Column(name = "create_date")
    private OffsetDateTime createDate;

    @Column(name = "close_date")
    private OffsetDateTime closeDate;

    @Column(name = "status_update_date", nullable = false)
    @CreationTimestamp
    private OffsetDateTime statusUpdateDate;

    @Column(name = "sub_request_status")
    private String subRequestStatus;
}
