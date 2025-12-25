package aston.lab.loandealserver.data.model

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.OneToMany
import jakarta.persistence.Table

@Entity
@Table(name = "cur_acc")
data class CurAcc(
    @Id @Column(name = "cur_acc_id", nullable = false) var curAccId: String,
    @Column(name = "bank_name", nullable = false) var bankName: String,
    @Column(name = "bik", nullable = false) var bik: String,
    @Column(name = "kpp", nullable = false) var kpp: String,
    @Column(name = "swift_code", nullable = false) var swiftCode: String,
    @OneToMany(mappedBy = "curAcc", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var loanDeals: MutableList<LoanDeal>? = null
)
