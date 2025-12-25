package aston.lab.loandealserver.data.specification

import aston.lab.loandealserver.data.model.DealLimit
import aston.lab.loandealserver.data.model.DealRequest
import aston.lab.loandealserver.data.model.LoanDeal
import java.time.OffsetDateTime
import org.springframework.data.jpa.domain.Specification

object LoanDealSpecification {

    /** Поиск точных совпадений кредитного номера */
    fun creditNumberEquals(creditNumber: String?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            creditNumber
                ?.takeIf { it.isNotBlank() }
                ?.let { criteriaBuilder.equal(root.get<String>("creditNumber"), creditNumber) }
        }

    /** Поиск точных совпадений имени клиента */
    fun nameClientEquals(nameClient: String?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            nameClient
                ?.takeIf { it.isNotBlank() }
                ?.let {
                    val dealRequest = root.join<LoanDeal, DealRequest>("dealRequest")
                    criteriaBuilder.equal(dealRequest.get<String>("nameClient"), nameClient)
                }
        }

    /** Поиск точных совпадений ИНН клиента */
    fun innClientEquals(innClient: String?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            innClient
                ?.takeIf { it.isNotBlank() }
                ?.let {
                    val dealRequest = root.join<LoanDeal, DealRequest>("dealRequest")
                    criteriaBuilder.equal(dealRequest.get<String>("innClient"), innClient)
                }
        }

    /** Поиск точных совпадений одобренной суммы */
    fun approvedAmountEquals(approvedAmount: Number?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            approvedAmount?.let {
                val dealLimit = root.join<LoanDeal, DealLimit>("dealLimit")
                criteriaBuilder.equal(dealLimit.get<Number>("approvedAmount"), approvedAmount)
            }
        }

    /** Поиск точных совпадений запрашиваемой сумма по траншу */
    fun takenAmountEquals(takenAmount: Number?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            takenAmount?.let {
                val dealRequest = root.join<LoanDeal, DealRequest>("dealRequest")
                criteriaBuilder.equal(dealRequest.get<Number>("takenAmount"), takenAmount)
            }
        }

    /** Поиск точных совпадений одобренной процентной ставки */
    fun approvedRateEquals(approvedRate: Number?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            approvedRate?.let {
                val dealLimit = root.join<LoanDeal, DealLimit>("dealLimit")
                criteriaBuilder.equal(dealLimit.get<Number>("approvedRate"), approvedRate)
            }
        }

    /** Поиск точных совпадений срока транша на кредит */
    fun termTrancheEquals(termTranche: Int?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            termTranche?.let { criteriaBuilder.equal(root.get<Number>("termTranche"), termTranche) }
        }

    /** Поиск по дате создания сделки (не раньше, чем указанная граница) */
    fun createDateGreaterThen(createDateFrom: OffsetDateTime?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            createDateFrom?.let {
                criteriaBuilder.greaterThanOrEqualTo(root.get("createDate"), createDateFrom)
            }
        }

    /** Поиск по дате создания сделки (не позже, чем указанная граница) */
    fun createDateLessThen(createDateTo: OffsetDateTime?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            createDateTo?.let {
                criteriaBuilder.lessThanOrEqualTo(root.get("createDate"), createDateTo)
            }
        }

    /** Поиск точных совпадений остатка по лимиту */
    fun remainingAmountEquals(remainingAmount: Number?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            remainingAmount?.let {
                val dealLimit = root.join<LoanDeal, DealLimit>("dealLimit")
                criteriaBuilder.equal(dealLimit.get<Number>("remainingAmount"), remainingAmount)
            }
        }

    /** Поиск точных совпадений по статусу договора */
    fun statusEquals(status: String?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            status?.let {
                criteriaBuilder.equal(criteriaBuilder.lower(root.get("status")), it.lowercase())
            }
        }

    /** Поиск по необходимости дополнительного согласования сделки */
    fun agreementEquals(agreement: Boolean?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            agreement?.let { criteriaBuilder.equal(root.get<Boolean>("agreement"), agreement) }
        }

    /** Поиск по результату согласования */
    fun agreementStatusEquals(agreementStatus: String?): Specification<LoanDeal> =
        Specification { root, _, criteriaBuilder ->
            agreementStatus?.let {
                criteriaBuilder.equal(root.get<String>("agreementStatus"), agreementStatus)
            }
        }
}
