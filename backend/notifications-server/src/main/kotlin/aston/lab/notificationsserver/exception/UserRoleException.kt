package aston.lab.notificationsserver.exception

class UserRoleException (override val message: String = "Доступ запрещен"): RuntimeException(message)
