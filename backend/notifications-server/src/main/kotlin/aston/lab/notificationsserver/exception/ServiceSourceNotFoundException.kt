package aston.lab.notificationsserver.exception

class ServiceSourceNotFoundException : RuntimeException {

    constructor() : super("Сервис источник не найден")

    constructor(message: String) : super(message)

    constructor(message: String, cause: Throwable) : super(message, cause)

}