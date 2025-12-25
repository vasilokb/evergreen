package aston.lab.loandealserver.data.model

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.math.BigDecimal
import java.util.UUID

@Entity
@Table(name = "deal_limit")
data class DealLimit(
    @Id @Column(name = "limit_id", nullable = false) var limitId: UUID,
    @Column(name = "approved_amount", nullable = false, precision = 15, scale = 2)
    var approvedAmount: BigDecimal,
    @Column(name = "approved_rate", nullable = false, precision = 5, scale = 2)
    var approvedRate: BigDecimal,
    @Column(name = "approved_term_months", nullable = false) var approvedTermMonths: Int,
    @Column(name = "remaining_amount", nullable = false) var remainingAmount: BigDecimal,
    @OneToMany(mappedBy = "dealLimit", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var loanDeals: MutableList<LoanDeal>? = null
)
