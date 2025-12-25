package aston.lab.loandealserver.data.constant

import com.fasterxml.jackson.annotation.JsonCreator
import org.slf4j.LoggerFactory

enum class FormOwnership(val description: String) {

    OOO("Общество с ограниченной ответственностью"),
    SP("Индивидуальный предприниматель"),
    OTHER("прочее");

    companion object {
        private val log = LoggerFactory.getLogger(FormOwnership::class.java)

        @JsonCreator
        @JvmStatic
        fun fromValue(value: String): FormOwnership {
            log.info(value)
            return FormOwnership.values().firstOrNull {
                it.description.equals(value, ignoreCase = true)
            } ?: throw IllegalArgumentException("Неизвестная форма собственности: $value")
        }
    }
}
