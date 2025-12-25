package aston.lab.loandealserver.data.model

import aston.lab.loandealserver.data.constant.FormOwnership
import aston.lab.loandealserver.data.constant.Purpose
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import java.math.BigDecimal

@Entity
@Table(name = "deal_request")
data class DealRequest(
    @Id @Column(name = "sub_request_id", nullable = false) var subRequestId: String,
    @Column(name = "main_request_id", nullable = false) var mainRequestId: Long,
    @Column(name = "taken_amount", nullable = false, precision = 15, scale = 2)
    var takenAmount: BigDecimal,
    @Enumerated(EnumType.STRING) @Column(name = "purpose", nullable = false) var purpose: Purpose,
    @Column(name = "name_client", nullable = false) var nameClient: String,
    @Column(name = "inn_client", nullable = false, length = 12) var innClient: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "form_ownership", nullable = false)
    var formOwnership: FormOwnership,
    @Column(name = "ogrn_client", nullable = false, length = 15) var ogrnClient: String,
    @Column(name = "okved_client", nullable = false) var okvedClient: String,
    @OneToOne(mappedBy = "dealRequest") var loanDeal: LoanDeal? = null
)
