package aston.lab.notificationsserver.exception

class TemplateNotFoundException : RuntimeException {

    constructor() : super("Шаблон уведомления не найден")

    constructor(message: String) : super(message)

    constructor(message: String, cause: Throwable) : super(message, cause)

}