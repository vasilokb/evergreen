package aston.lab.loanrequest.demo.data.repository


import aston.lab.loanrequest.demo.data.model.LoanPurpose
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface LoanPurposeRepository : JpaRepository<LoanPurpose, Int> {

    fun findByName(name: String): Optional<LoanPurpose>

    fun findByDescription(description: String): Optional<LoanPurpose>

}