from enum import Enum

class RoleEnum(Enum):
    ADMIN = 'ADMIN'
    OPERATOR = 'OPERATOR'
    CLIENT_MANAGER = 'CLIENT_MANAGER'

class StatusEnum(Enum):
    ACTIVE = 'ACTIVE'
    NOT_ACTIVE = 'NOT_ACTIVE'
    BLOCKED = 'BLOCKED'

class TypeEnum(Enum):
    EMPLOYEE = 'EMPLOYEE'
    CLIENT = 'CLIENT'

class PositionEnum(Enum):
    MANAGER = "Менеджер"
    CREDIT_MANAGER = "Кредитный менеджер"