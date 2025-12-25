package aston.lab.notificationsserver.exception

class MissingKafkaHeaderException : RuntimeException {

    constructor() : super("В сообщении kafka отсутствует ожидаемый header")

    constructor(message: String) : super(message)

    constructor(message: String, cause: Throwable) : super(message, cause)

}