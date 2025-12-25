package aston.lab.notificationsserver.data.model.enums

import aston.lab.notificationsserver.exception.ServiceSourceNotFoundException
import com.fasterxml.jackson.annotation.JsonCreator

enum class ServiceSource(val description: String) {

    LIMIT("MS Limit"),
    CLIENT("MS Client"),
    LOAN_REQUEST("MS LoanRequest"),
    AUTHORIZATION("MS Authorization"),
    LOAN_DEAL("MS LoanDeal"),
    CURRENT_ACCOUNT("MS CurrentAccount");

    companion object {
        @JvmStatic
        @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
        fun fromDescription(description: String): ServiceSource {

            return ServiceSource.entries.firstOrNull { it.description.equals(description, ignoreCase = true) }
                ?: throw ServiceSourceNotFoundException("Сервис источник не найден - $description")
        }
    }

}
