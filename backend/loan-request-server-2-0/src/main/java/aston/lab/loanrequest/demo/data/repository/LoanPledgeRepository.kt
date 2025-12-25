package aston.lab.loanrequest.demo.data.repository


import aston.lab.loanrequest.demo.data.model.LoanPledge
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface LoanPledgeRepository : JpaRepository<LoanPledge, Int> {

    fun findByName(name: String): Optional<LoanPledge>

    fun findByDescription(description: String): Optional<LoanPledge>

}