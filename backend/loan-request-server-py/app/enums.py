from enum import Enum
import sys

class AffiliationTypeEnum(Enum):
    founder = "founder"
    director = "director"
    guarantor = "guarantor"

class AffiliatedLoadRelationTypeEnum(Enum):
    GUARANTEE = 'Гарант'
    GUARANTOR = 'Поручитель'

class StatusNameEnum(Enum):
    DRAFT = 'DRAFT'
    APPROVED = 'APPROVED'
    PRELIMINARY_APPROVED = 'PRELIMINARY_APPROVED'
    REJECTED_BY_BANK_INITIATIVE = 'REJECTED_BY_BANK_INITIATIVE'
    REJECTED_BY_CLIENT_INITIATIVE = 'REJECTED_BY_CLIENT_INITIATIVE'
    REJECTED_DUE_TO_EXPIRY = 'REJECTED_DUE_TO_EXPIRY'
    UNDER_REVIEW = 'UNDER_REVIEW'
    UNDER_APPROVAL = 'UNDER_APPROVAL'
    CLOSED = 'CLOSED'


class StatusDescriptionEnum(Enum):
    DRAFT = "Черновик"
    APPROVED = "Одобрена"
    PRELIMINARY_APPROVED = "Предварительно одобрена"
    REJECTED_BY_BANK_INITIATIVE = 'Отказ по инициативе банка'
    REJECTED_BY_CLIENT_INITIATIVE = 'Отказ по инициативе клиента'
    REJECTED_DUE_TO_EXPIRY = 'Отказ по истечению срока действия'
    UNDER_REVIEW = 'На рассмотрении'
    UNDER_APPROVAL = 'На согласовании'
    CLOSED = 'Закрыта'


class LoanRequestFormOwnershipEnum(Enum):
    limited_liability_company = 'Общество с ограниченной ответственностью'
    individual_entrepreneur = 'Индивидуальный предприниматель'
    other = 'Прочее'



if __name__ == "__main__":
    print(sys.getsizeof(LoanRequestFormOwnershipEnum.individual_entrepreneur))
