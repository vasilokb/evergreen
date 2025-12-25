package aston.lab.notificationsserver.exception

class NotificationStatusNotFoundException : RuntimeException {

    constructor() : super("Статус отправки уведомления не найден")

    constructor(message: String) : super(message)

    constructor(message: String, cause: Throwable) : super(message, cause)

}