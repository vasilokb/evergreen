package aston.lab.loanrequest.demo.data.model

import aston.lab.loanrequest.demo.data.constant.FormOwnership
import aston.lab.loanrequest.demo.data.converter.FormOwnershipConverter
import aston.lab.loanrequest.demo.data.model.listener.LoanRequestListener
import jakarta.persistence.*
import org.hibernate.annotations.UuidGenerator
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.*


@Entity
@Table(name = "loan_request")
@EntityListeners(LoanRequestListener::class)
data class LoanRequest(

    @Column(name = "status_id", insertable = false, updatable = false)
    var oldStatusId: Int? = null,

    @Id
    @Column(name = "request_id")
    @GeneratedValue
    @UuidGenerator
    var requestId: UUID? = null,

    @Column(name = "main_request_id")
    var mainRequestId: Long,

    @Column(name = "create_date")
    var createDate: OffsetDateTime = OffsetDateTime.now(),

    @Column(name = "amount", nullable = false)
    var amount: BigDecimal,

    @Column(name = "term_months", nullable = false)
    var termMonths: Short,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purpose_id", nullable = false)
    var purpose: LoanPurpose,

    @Column(name = "manager_id", nullable = false)
    var managerId: UUID,

    @Column(name = "close_date")
    var closeDate: OffsetDateTime?= null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "status_id", nullable = false)
    var status: LoanStatus? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pledge_id", nullable = false)
    var pledge: LoanPledge,

    @Column(name = "comment")
    var comment: String? = null,

    @Column(name = "client_id", nullable = false)
    var clientId: UUID,

    @Column(name = "name_client", nullable = false)
    var nameClient: String,

    @Convert(converter = FormOwnershipConverter::class)
    @Column(name = "form_ownership", nullable = false)
    var formOwnership: FormOwnership,

    @Column(name = "inn_client", nullable = false)
    var innClient: String,

    @Column(name = "ogrn_client", nullable = false)
    var ogrnClient: String,

    @Column(name = "okved_client", nullable = false)
    var okvedClient: String,
)