package aston.lab.loanrequest.demo.data.repository

import aston.lab.loanrequest.demo.data.model.LoanRequest
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID


@Repository
interface LoanRequestRepository: JpaRepository<LoanRequest, UUID> {

    fun findByClientId(clientId: UUID): List<LoanRequest>

    @EntityGraph( attributePaths = [ "purpose", "pledge", "status" ] )
    fun findByRequestId(requestId: UUID): LoanRequest?

    fun findByClientIdAndStatusId(clientId: UUID, statusId: Int): List<LoanRequest>

    fun findAll(specification: Specification<LoanRequest>,  pageable: Pageable): Page<LoanRequest>

    fun findByRequestIdIn(requestIds: List<UUID>): List<LoanRequest>

}
