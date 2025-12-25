package aston.lab.loanrequest.demo.data.repository

import aston.lab.loanrequest.demo.data.model.SubRequest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface SubRequestRepository: JpaRepository<SubRequest, UUID> {

    fun findByMainRequestRequestId(requestId: UUID): Optional<List<SubRequest>>

    fun existsByMainRequestRequestId (requestId: UUID): Boolean
}
