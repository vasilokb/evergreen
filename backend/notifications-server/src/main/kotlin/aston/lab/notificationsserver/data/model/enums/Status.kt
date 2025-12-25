package aston.lab.notificationsserver.data.model.enums

import aston.lab.notificationsserver.exception.NotificationStatusNotFoundException

enum class Status {
    PENDING,
    SENT,
    DELIVERED,
    ERROR;

    companion object {
        @JvmStatic
        fun fromValue(value: String): Status {
            try{
                return Status.valueOf(value)
            } catch (e: IllegalArgumentException) {
                throw NotificationStatusNotFoundException("Статус отправки уведомления не найден - $value")
            }
        }
    }

}
