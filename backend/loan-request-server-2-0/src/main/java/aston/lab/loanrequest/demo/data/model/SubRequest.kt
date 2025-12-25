package aston.lab.loanrequest.demo.data.model

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.*

@Entity
@Table(name = "sub_request")
data class SubRequest(

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    var requestId: UUID,

    @Column(name = "sub_request_id", nullable = false)
    var subRequestId: String,

    @ManyToOne
    @JoinColumn(name = "request_id", referencedColumnName = "request_id")
    var mainRequest: LoanRequest,

    @Column(name = "taken_amount")
    var takenAmount: BigDecimal,

    @Column(name = "create_date")
    var createDate: OffsetDateTime,

    @Column(name = "close_date")
    var closeDate: OffsetDateTime,

    @Column(name = "status_update_date", nullable = false)
    @CreationTimestamp
    var statusUpdateDate: OffsetDateTime,

    @Column(name = "sub_request_status")
    var subRequestStatus: String,
)