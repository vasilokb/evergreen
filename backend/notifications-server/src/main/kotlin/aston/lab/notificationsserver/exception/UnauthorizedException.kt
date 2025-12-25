package aston.lab.notificationsserver.exception

class UnauthorizedException(override val message: String = "Требуется авторизация") :RuntimeException(message)
