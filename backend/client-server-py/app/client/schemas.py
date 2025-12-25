from decimal import Decimal
from enum import Enum
from typing import Any, Self
from uuid import UUID

from pydantic import BaseModel, ConfigDict, EmailStr, Field, field_validator


class ClientBase(BaseModel):
    inn: str = Field(..., min_length=10, max_length=12, description="ИНН (10 или 12 цифр)")
    ogrn: str = Field(..., min_length=13, max_length=15, description="ОГРН (13 или 15 цифр)")
    form_ownership_id: UUID = Field(
        ..., alias="formOwnershipId", description="Id формы собственности в БД"
    )
    full_name_client: str = Field(
        ..., alias="fullNameClient", description="Полное наименование клиента"
    )
    name_client: str = Field(
        None, alias="nameClient", description="Краткое наименование клиента"
    )
    okved_id: UUID = Field(..., alias="okvedId", description="Id записи ОКВЭД из БД")
    business_vol_id: UUID = Field(
        ..., alias="businessVolId", description="Id размера бизнеса из БД"
    )
    cur_acc_id: str | None = Field(
        None, alias="curAccId", min_length=20, max_length=20, description="Расчётный счёт (20 цифр)"
    )
    address_legal: str = Field(..., alias="addressLegal", description="Юридический адрес")
    client_representative_id: UUID = Field(
        ..., alias="clientRepresentativeId", description="Id представителя клиента"
    )

    manager_id: UUID = Field(..., alias="managerId", description="Id менеджера банка")
    employee_id: UUID = Field(..., alias="employeeId", description="Id менеджера банка")
    category_id: UUID = Field(..., alias="categoryId", description="Id менеджера банка")
    revenue: Decimal | None = Field(None, ge=0, description="Годовой доход клиента")

    @field_validator("inn", "ogrn", "cur_acc_id")
    def validate_numeric_fields(cls, value: Any) -> Self:
        if not value.isdigit():
            raise ValueError("Поле должно содержать только цифры")
        return value

    model_config = ConfigDict(populate_by_name=True)


class ClientInfo(ClientBase):
    phones: list[str] = Field(
        ..., alias="telNumber", description="Список номеров телефона клиента (E.164)"
    )

    @field_validator("phones")
    def unique_tel_numbers(cls, v):
        if len(v) != len(set(v)):
            raise ValueError("Телефонные номера должны быть уникальными")
        return v

    @field_validator("phones")
    def validate_ru_phone_format(cls, v):
        import re
        ru_pattern = re.compile(r"^\+7\d{10}$")
        for number in v:
            if not ru_pattern.match(number):
                raise ValueError("Неверный формат телефона: ожидался формат +7XXXXXXXXXX")
        return v


class ClientInn(BaseModel):
    inn: str = Field(..., min_length=10, max_length=12, description="ИНН (10 или 12 цифр)")


class ClientInnResponse(BaseModel):
    full_name_client: str | None = Field(
        None, alias="fullNameClient", description="Полное наименование клиента"
    )
    name_client: str | None = Field(
        None, alias="nameClient", description="Краткое наименование клиента"
    )
    address_legal: str | None = Field(None, alias="addressLegal", description="Юридический адрес")
    model_config = ConfigDict(populate_by_name=True)


class ClientPhoneID(BaseModel):
    client_id: UUID | None = None
    model_config = ConfigDict(populate_by_name=True)


class ClientPhone(ClientPhoneID):
    number: str = Field(..., alias="telNumber", pattern=r"^\+7\d{10}$", description="Номер телефона (E.164)")


class ClientUUID(BaseModel):
    id: UUID = Field(..., alias="clientId", description="UUID клиента")


class ClientCreateResponse(ClientUUID, ClientBase):
    pass


class ClientListUUID(BaseModel):
    uuid_clients: list[UUID] = Field(..., alias="updatedClients",
                                     description="Список идентификаторов клиентов, которых необходимо деактивировать или активировать")

    model_config = ConfigDict(validate_by_name=True, validate_by_alias=True)


class ClientIsActive(BaseModel):
    is_active: bool = Field(..., alias="isActive", description="Статус активности клиентов ")
    model_config = ConfigDict(populate_by_name=True)


class ClientActiveFilter(ClientListUUID, ClientIsActive):
    pass


class ClientUpdateResult(ClientIsActive):
    id: UUID = Field(..., alias="updatedClients",
                     description="UUID клиента, который необходимо деактивировать или активировать")
    model_config = ConfigDict(populate_by_name=True)


class ClientActivationResponse(BaseModel):
    updatedClients: list[ClientUpdateResult]


class OperationMessage(BaseModel):
    message: str


class ClientSearchQuery(BaseModel):
    name_client: str | None = Field(
        None, alias="nameClient", description="Краткое наименование клиента"
    )
    ogrn: str | None = Field(None, min_length=13, max_length=15, description="ОГРН (13 или 15 цифр)")
    inn: str | None = Field(None, min_length=10, max_length=12, description="ИНН (10 или 12 цифр)")

    model_config = ConfigDict(populate_by_name=True)


class ClientSearchInfo(BaseModel):
    name_client: str = Field(..., description="Наименование клиента")
    inn: str = Field(..., description="ИНН клиента", min_length=10, max_length=12)
    ogrn: str = Field(..., description="ОГРН клиента", min_length=13, max_length=15)
    isActive: bool = Field(..., description="Статус активности клиента")

    model_config = ConfigDict(populate_by_name=True)


class ClientSearchResponse(BaseModel):
    clients: list[ClientSearchInfo] = Field(..., description="Список найденных клиентов")


class MetaResponse(BaseModel):
    page: int = Field(..., description="Текущая страница")
    totalPages: int = Field(..., description="Общее количество страниц")
    sortClientName: str | None = Field(None, description="Параметр сортировки")


class ClientListResponse(BaseModel):
    totalItems: list[ClientSearchInfo] = Field(..., description="Список клиентов")
    meta: MetaResponse = Field(..., description="Метаинформация")


class RepresentativeResponse(BaseModel):
    id: UUID = Field(..., description="Id записи о представителе клиента в таблице client_representative")
    full_name: str = Field(
        ..., alias="fullName", description="Полное имя представителя клиента"
    )
    job_title: str = Field(
        ..., alias="jobTitle", description="Наименование должности представителя клиента"
    )

    email: EmailStr = Field(
        ..., description="E-mail представителя клиента"
    )
    model_config = ConfigDict(populate_by_name=True, from_attributes=True)


class FormOwnershipResponse(BaseModel):
    id: UUID = Field(..., description="Id записи о форме собственности клиента в таблице client_representative")
    full_name: str = Field(
        ..., alias="fullName", description="Полное наименование формы собственности"
    )
    name: str = Field(
        ..., description="Cокращенное наименование формы собственности"
    )

    model_config = ConfigDict(populate_by_name=True, from_attributes=True)


class OkvedResponse(BaseModel):
    id: UUID = Field(..., description="Id записи о форме собственности клиента в таблице okved")
    code: str = Field(
        ..., description="Код ОКВЭД"
    )
    name: str = Field(
        ..., description="Расшифровка кода ОКВЭД"
    )

    model_config = ConfigDict(from_attributes=True)


class BusinessVolumeResponse(BaseModel):
    id: UUID = Field(..., description="Уникальный идентификатор")
    category: str = Field(
        ..., description="Выбранный объем бизнеса"
    )

    model_config = ConfigDict(from_attributes=True)


class AssignManagerResponse(BaseModel):
    manager_id: UUID = Field(..., description="Уникальный идентификатор")
    client_count: int = Field(..., alias="clientCount", description="Количество клиентов")

    model_config = ConfigDict(populate_by_name=True, from_attributes=True)


class SortOrder(str, Enum):
    ASC = "ASC"
    DESC = "DESC"


class ClientDetailedResponse(BaseModel):
    inn: str = Field(..., description="ИНН клиента")
    ogrn: str = Field(..., description="ОГРН клиента")
    full_name_client: str = Field(
        ..., alias="fullNameClient", description="Полное наименование Клиента"
    )
    name_client: str | None = Field(
        None, alias="nameClient", description="Сокращенное имя клиента"
    )
    form_ownership: str = Field(
        ..., alias="formOwnership", description="Полное наименование формы собственности"
    )
    form_ownership_abb: str = Field(
        ..., alias="formOwnershipAbb", description="Сокращенное наименование формы собственности"
    )
    okved: str = Field(..., description="Код по классификатору видов экономической деятельности")
    business_vol: str = Field(..., alias="businessVol", description="Объем бизнеса")
    address_legal: str = Field(..., alias="addressLegal", description="Адрес")
    client_representative: str = Field(
        ..., alias="clientRepresentative", description="Представитель клиента"
    )
    job: str = Field(..., description="Должность представителя")
    email: str = Field(..., description="Почта представителя клиента")
    revenue: Decimal = Field(..., description="Доход")
    manager_id: UUID = Field(..., alias="managerId", description="Идентификатор менеджера")
    tel_number: list[str] = Field(..., alias="telNumber", description="Номер телефона")
    cur_acc_id: str = Field(..., alias="curAccId", description="Счет")
    is_active: bool = Field(..., alias="isActive", description="Активен/Неактивен")

    model_config = ConfigDict(populate_by_name=True)


class ClientBKIResponse(BaseModel):
    form_ownership_abb: str = Field(..., alias="organizationName", description="Название организации")
    address_legal: str = Field(..., alias="legalAddress", description="Юридический адрес компании")
    ogrn: str = Field(..., description="Основной государственный регистрационный номер", min_length=13, max_length=15)
    inn: str = Field(..., description="Идентификационный номер налогоплательщика", min_length=10, max_length=12)
    full_name_client: str = Field(..., alias="fullName", description="ФИО генерального директора")
    tel_number: list[str] = Field(..., alias="contactPhone", description="Контактный телефон")

    model_config = ConfigDict(populate_by_name=True)
