package aston.lab.loanrequest.demo.data.repository


import aston.lab.loanrequest.demo.data.model.LoanStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface LoanStatusRepository: JpaRepository<LoanStatus, Int> {

    fun findByName(name: String): Optional<LoanStatus>

    fun findByIdIn(statusIds: List<Int>): List<LoanStatus>
}
