package aston.lab.loandealserver.data.constant

import com.fasterxml.jackson.annotation.JsonCreator
import org.slf4j.LoggerFactory

enum class Purpose(val description: String) {

    WORKING_CAPITAL("Пополнение оборотных средств"),
    BUSINESS_EXPANSION("Расширение бизнеса"),
    REFINANCING("Рефинансирование"),
    EQUIPMENT_PURCHASE("Приобретение оборудования/средств бизнеса"),
    CONTRACT_44_FZ("Исполнение контракта 44-ФЗ"),
    CONTRACT_223_FZ("Исполнение контракта 223-ФЗ");

    companion object {
        private val log = LoggerFactory.getLogger(Purpose::class.java)

        @JsonCreator
        @JvmStatic
        fun fromValue(value: String): Purpose {
            log.info(value)
            return values().firstOrNull { it.description.equals(value, ignoreCase = true) }
                ?: throw IllegalArgumentException("Неизвестная цель: $value")
        }
    }
}
