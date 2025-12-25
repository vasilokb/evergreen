package aston.lab.loanrequest.demo.data.constant

import com.fasterxml.jackson.annotation.JsonCreator
import org.slf4j.LoggerFactory

enum class Status(val description: String) {

    DRAFT("Draft"),
    APPROVED("Approved"),
    PRELIMINARY_APPROVED("Preliminary approved"),
    REJECTED_BY_BANK_INITIATIVE("Rejected by bank initiative"),
    REJECTED_BY_CLIENT_INITIATIVE("Rejected by client initiative"),
    REJECTED_DUE_TO_EXPIRY("Rejected due to expiry"),
    UNDER_REVIEW("Under review"),
    UNDER_APPROVAL("Under approval"),
    DELETED("Deleted"),
    CLOSED("Closed");

    companion object {
        private val log = LoggerFactory.getLogger(FormOwnership::class.java)

        @JsonCreator
        @JvmStatic
        fun fromValue(value: String): Status {
            log.info(value)
            return Status.entries.firstOrNull { it.description.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException("Неизвестный статус: $value")
        }

        @JsonCreator
        @JvmStatic
        fun fromNameToEnum(name: String): Status {
            return try {
                Status.valueOf(name)
            } catch (e: IllegalArgumentException) {
                fromValue(name)
            }
        }

    }
}
