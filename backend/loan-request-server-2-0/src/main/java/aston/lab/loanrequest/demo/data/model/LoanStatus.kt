package aston.lab.loanrequest.demo.data.model

import jakarta.persistence.*
import lombok.EqualsAndHashCode

@Entity
@Table(name = "status")
@EqualsAndHashCode
data class LoanStatus(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    var id: Int,

    @Column(name = "name", nullable = false, unique = true)
    var name: String,

    @Column(name = "description", nullable = false)
    var description: String,

    @OneToMany(mappedBy = "status", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var loanRequests: MutableList<LoanRequest>? = null
    )