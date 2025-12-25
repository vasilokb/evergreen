package aston.lab.loandealserver.data.constant

import aston.lab.loandealserver.exception.LoanDealStatusValidationException

enum class Status {

    UNDER_APPROVAL,
    REJECTED_BY_CLIENT,
    ISSUED,
    REJECTED_BY_BANK,
    CLOSED,
    ERROR,
    PAYMENT_FAILURE_DUE_TO_CLIENT,
    PAYMENT_FAILURE_DUE_TO_BANK;

    companion object {
        fun fromString(value: String): Status {
            return enumValueOf<Status>(value.uppercase())
        }

        private val allowedTransitions =
            mapOf(
                ERROR to setOf(UNDER_APPROVAL),
                UNDER_APPROVAL to setOf(ISSUED, REJECTED_BY_BANK, REJECTED_BY_CLIENT, ERROR),
                ISSUED to setOf(PAYMENT_FAILURE_DUE_TO_BANK, PAYMENT_FAILURE_DUE_TO_CLIENT, CLOSED),
                PAYMENT_FAILURE_DUE_TO_BANK to setOf(CLOSED)
            )

        fun validateStatusChange(oldStatus: Status, newStatus: Status): Status {
            if (allowedTransitions[oldStatus]?.contains(newStatus) == true) {
                return newStatus
            }
            throw LoanDealStatusValidationException(
                "Некорректный запрос. Проверьте корректность статуса"
            )
        }
    }
}
