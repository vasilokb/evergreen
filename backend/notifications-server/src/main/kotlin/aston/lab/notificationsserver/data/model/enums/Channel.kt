package aston.lab.notificationsserver.data.model.enums

import aston.lab.notificationsserver.exception.ChannelNotFoundException
import com.fasterxml.jackson.annotation.JsonCreator

enum class Channel(val description: String) {

    SMS("sms"),
    EMAIL("email"),
    PUSH("push");

    companion object {
        @JvmStatic
        @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
        fun fromDescription(description: String): Channel {

            return Channel.entries.firstOrNull{ it.description.equals(description, ignoreCase = true) }
                ?: throw ChannelNotFoundException("Канал уведомления не найден - $description")
        }
    }
}
