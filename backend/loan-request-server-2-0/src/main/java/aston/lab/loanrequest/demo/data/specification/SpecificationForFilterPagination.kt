package aston.lab.loanrequest.demo.data.specification

import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.model.LoanStatus
import jakarta.persistence.criteria.JoinType
import java.math.BigDecimal
import java.time.LocalDate
import org.springframework.data.jpa.domain.Specification

object SpecificationForFilterPagination {
    fun mainRequestIdEquals(mainRequestId: String?): Specification<LoanRequest> {
        return Specification { root, query, criteriaBuilder ->
            mainRequestId?.let {
                criteriaBuilder.equal(root.get<String>("mainRequestId"), mainRequestId)
            }
        }
    }

    fun nameClientEquals(nameClient: String?): Specification<LoanRequest> {
        return Specification { root, query, criteriaBuilder ->
            nameClient?.let {
                criteriaBuilder.equal(root.get<String>("nameClient"), nameClient)
            }
        }
    }

    fun innClientEquals(innClient: String?): Specification<LoanRequest> {
        return Specification { root, query, criteriaBuilder ->
            innClient?.let {
                criteriaBuilder.equal(root.get<String>("innClient"), innClient)
            }
        }
    }

    fun amountEquals(amount: BigDecimal?): Specification<LoanRequest> {
        return Specification { root, query, criteriaBuilder ->
            amount?.let {
                criteriaBuilder.equal(root.get<BigDecimal>("amount"), amount)
            }
        }
    }

    fun termMonthsEquals(termMonths: Int?): Specification<LoanRequest> {
        return Specification { root, query, criteriaBuilder ->
            termMonths?.let {
                criteriaBuilder.equal(root.get<Int>("termMonths"), termMonths)
            }
        }
    }

    fun purposeIdEquals(purposeId: Int?): Specification<LoanRequest> {
        return Specification { root, query, criteriaBuilder ->
            purposeId?.let {
                val statusJoin = root.join<LoanRequest, LoanPurpose>("purpose", JoinType.LEFT)
                criteriaBuilder.equal(statusJoin.get<Int>("id"), purposeId)
            }
        }
    }

    fun statusIdEquals(statusId: Int?): Specification<LoanRequest> {
        return Specification { root, query, criteriaBuilder ->
            statusId?.let {
                val statusJoin = root.join<LoanRequest, LoanStatus>("status", JoinType.LEFT)
                criteriaBuilder.equal(statusJoin.get<Int>("id"), statusId)
            }
        }
    }

    fun createdDateRange(createDateFrom: LocalDate?, createDateTo: LocalDate?): Specification<LoanRequest> {
        return Specification { root, query, criteriaBuilder ->
            when {
                createDateFrom == null && createDateTo == null -> null
                createDateFrom != null && createDateTo != null ->
                    criteriaBuilder.between(root.get("createDate"), createDateFrom, createDateTo)
                createDateFrom != null ->
                    criteriaBuilder.greaterThanOrEqualTo(root.get("createDate"), createDateFrom)
                else ->
                    criteriaBuilder.lessThanOrEqualTo(root.get("createDate"), createDateTo)
            }
        }
    }
}