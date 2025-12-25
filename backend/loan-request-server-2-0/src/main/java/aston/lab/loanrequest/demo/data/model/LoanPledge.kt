package aston.lab.loanrequest.demo.data.model

import jakarta.persistence.*

@Entity
@Table(name = "pledge")
data class LoanPledge(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Int,

    @Column(name = "name", nullable = false, unique = true)
    var name: String,

    @Column(name = "description", nullable = false)
    var description: String,

    @OneToMany(mappedBy = "pledge", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var loanRequests: MutableList<LoanRequest>? = null,
)