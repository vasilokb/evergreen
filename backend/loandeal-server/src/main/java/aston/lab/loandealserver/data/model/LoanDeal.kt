package aston.lab.loandealserver.data.model

import aston.lab.loandealserver.data.constant.AgreementStatus
import aston.lab.loandealserver.data.constant.Status
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.UUID
import org.hibernate.annotations.UuidGenerator

@Entity
@Table(name = "loan_deal")
data class LoanDeal(
    @Id
    @Column(name = "deal_id", nullable = false)
    @GeneratedValue
    @UuidGenerator
    val dealId: UUID? = null,
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_request_id")
    var dealRequest: DealRequest? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "limit_id")
    var dealLimit: DealLimit? = null,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "cur_acc_id") var curAcc: CurAcc? = null,
    @Column(name = "credit_number", nullable = false) var creditNumber: String,
    @Column(name = "create_date", nullable = false) var createDate: OffsetDateTime,
    @Column(name = "close_date", nullable = false) var closeDate: OffsetDateTime,
    @Column(name = "term_tranche", nullable = false) var termTranche: Short,
    @Column(name = "repay_tranche") var repayTranche: String,
    @Enumerated(EnumType.STRING) @Column(name = "status", nullable = false) var status: Status,
    @Column(name = "manager_id", nullable = false) var managerId: UUID,
    @Column(name = "agreement", nullable = false) var agreement: Boolean,
    @Enumerated(EnumType.STRING)
    @Column(name = "agreement_status")
    var agreementStatus: AgreementStatus?,
    @Column(name = "comment") var comment: String?,
    @Column(name = "cur_account_id") var curAccountId: UUID
)
