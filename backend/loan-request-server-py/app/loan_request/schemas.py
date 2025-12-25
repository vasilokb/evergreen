from decimal import Decimal
from typing import Union
from uuid import UUID

from pydantic import BaseModel, Field, ConfigDict, field_validator


class ClientResponse(BaseModel):
    client_name: str = Field(description="Сокращенное наименование Клиента", alias="clientName")
    inn: str = Field(description="Идентификационный номер налогоплательщика (ИНН) клиента")
    ogrn: str = Field(description="Основной государственный регистрационный номер (ОГРН) клиента")
    opf: str = Field(description="Полное наименование формы собственности")
    okved: str = Field(description="Код по классификатору видов экономической деятельности")

    model_config = ConfigDict(validate_by_name=True, validate_by_alias=True)


class ClientID(BaseModel):
    client_id: UUID


class LoanRequestResponse(BaseModel):
    request_id: str | UUID = Field(description="Уникальный идентификатор главной заявки", alias="requestId")
    amount: Decimal = Field(description="Запрашиваемая сумма")
    term_months: int = Field(description="Срок кредита в месяцах", alias="termMonth")

    # purpose и pledge как в документации
    purpose: str = Field(description="Цель финансирования")
    pledge: str = Field(description="Сокращенное наименование Клиента")

    comment: str | None = Field(description="комментарии к заявке", )
    name_client: str = Field(description="Сокращенное имя клиента", alias="nameClient")
    form_ownership: str = Field(description="Форма собственности", alias="formOwnership")
    inn_client: str = Field(description="ИНН клиента", alias="innClient")
    ogrn_client: str = Field(description="ОГРН клиент", alias="ogrnClient")
    okved_client: str = Field(description="ОКВЭД", alias="okvedClient")

    model_config = ConfigDict(validate_by_name=True)

    @field_validator('purpose','pledge', mode='before')
    @classmethod
    def capitalize(cls, value) -> str:
        return value.name

class PurposeResponse(BaseModel):
    id: int
    name: str
    description: str

class LoanRequestDAORequest(BaseModel):
    request_id: UUID


class SubrequestReq(BaseModel):
    sub_request_id: str = Field(description="Сокращенное имя клиента", alias="mainRequestId")
    take_amount: Decimal = Field(description="Сокращенное имя клиента", alias="takenAmount")
    request_id: str | UUID = Field(description="Сокращенное имя клиента", alias="requestId")
    comment: str = Field(description="Сокращенное имя клиента")
    sub_request_status: str | None = Field(description="Статус дочерней заявки", default=None)

    model_config = ConfigDict(validate_by_name=True, validate_by_alias=True)


def generate_trivial_schema(attrs: dict):
    """return TrivialSchema(BaseModel) with key : type(value) annotations"""

    annotations_dict = {k:type(v) for k,v in attrs.items()}

    return type("TrivialSchema", (BaseModel,), {"__annotations__": annotations_dict,})
