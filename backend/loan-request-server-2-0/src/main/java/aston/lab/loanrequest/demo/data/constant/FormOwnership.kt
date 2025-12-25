package aston.lab.loanrequest.demo.data.constant

import com.fasterxml.jackson.annotation.JsonCreator
import org.slf4j.LoggerFactory

enum class FormOwnership(val description: String) {

    OOO("Общество с ограниченной ответственностью"),
    SP("Индивидуальный предприниматель"),
    OTHER("прочее");

    companion object {
        private val log = LoggerFactory.getLogger(FormOwnership::class.java)

        @JvmStatic
        fun fromValue(value: String): FormOwnership {
            log.info(value)
            return entries.firstOrNull { it.description.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException("Неизвестная форма собственности: $value")
        }

        @JsonCreator
        @JvmStatic
        fun fromNameToEnum(name: String): FormOwnership {
            return try {
                valueOf(name)
            } catch (e: IllegalArgumentException) {
                fromValue(name)
            }
        }
    }
}