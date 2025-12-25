package aston.lab.notificationsserver.exception

class ChannelNotFoundException : RuntimeException {

    constructor() : super("Канал уведомлений не найден")

    constructor(message: String) : super(message)

    constructor(message: String, cause: Throwable) : super(message, cause)

}