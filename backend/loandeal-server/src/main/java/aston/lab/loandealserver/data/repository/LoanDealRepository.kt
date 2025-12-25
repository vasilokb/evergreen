package aston.lab.loandealserver.data.repository

import aston.lab.loandealserver.data.model.LoanDeal
import java.util.Optional
import java.util.UUID
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface LoanDealRepository : JpaRepository<LoanDeal, UUID>, JpaSpecificationExecutor<LoanDeal> {

    @EntityGraph(attributePaths = ["dealRequest", "dealLimit"])
    fun findByDealRequestInnClient(innClient: String): List<LoanDeal>

    @EntityGraph(attributePaths = ["curAcc", "dealLimit"])
    fun findWithCurAccAndDealLimitByDealId(dealId: UUID): Optional<LoanDeal>

    @EntityGraph(attributePaths = ["curAcc", "dealRequest"])
    fun findWithCurAccAndDealRequestByDealId(dealId: UUID): Optional<LoanDeal>

    @EntityGraph(attributePaths = ["dealLimit", "dealRequest"])
    fun findWithDealLimitAndDealRequestByDealId(dealId: UUID): Optional<LoanDeal>

    @EntityGraph(attributePaths = ["dealRequest", "dealLimit"])
    override fun findAll(spec: Specification<LoanDeal>?, pageable: Pageable): Page<LoanDeal>

    @Query(
        """
        SELECT EXISTS (
            SELECT 1 FROM LoanDeal
            WHERE curAccountId = :currAccId
            AND status IN ('UNDER_APPROVAL', 'ISSUED', 'ERROR', 'PAYMENT_FAILURE_DUE_TO_BANK')
        )"""
    )
    fun hasActiveDeals(currAccId: UUID): Boolean
}
