import factory
import uuid
from app.loan_request import models
from faker import Faker

from app.enums import AffiliationTypeEnum, StatusNameEnum, StatusDescriptionEnum, LoanRequestFormOwnershipEnum, \
    AffiliatedLoadRelationTypeEnum

fake = Faker("ru_RU")


class Pledge(factory.Factory):
    class Meta:
        model = models.Pledge

    id = factory.LazyFunction(lambda : fake.random_int(100000000, 1000000000))
    name = factory.LazyFunction(fake.name)
    description = fake.text(max_nb_chars=100)


class SubRequest(factory.Factory):
    class Meta:
        model = models.SubRequest

    id = factory.LazyFunction(uuid.uuid4)
    sub_request_id = str(fake.random_int(min=100000000, max=999999999))
    request_id = factory.LazyAttribute(lambda obj: obj.request.request_id )
    take_amount = fake.pydecimal(10,2)
    create_date = fake.date_time()
    status_update_date = fake.date_time()
    close_date = fake.date_time()
    sub_request_status = fake.text(max_nb_chars=200)
    comment = fake.text(max_nb_chars=200)
    request = factory.SubFactory('test.factories.LoanRequest')

class DocumentTemplates(factory.Factory):
    class Meta:
        model = models.DocumentTemplates

    id = factory.LazyFunction(uuid.uuid4)
    code = factory.LazyFunction(lambda: ' '.join(fake.words()))
    name = factory.LazyFunction(lambda: ' '.join(fake.words()))
    content = factory.LazyFunction(lambda: ' '.join(fake.words()))
    createdAt = fake.date_time()
    updatedAt = fake.date_time()


class Purpose(factory.Factory):
    class Meta:
        model = models.Purpose

    id = factory.LazyFunction(lambda: fake.random_int(min=100000000, max=999999999))
    name = fake.word()
    description = fake.word()


class Status(factory.Factory):
    class Meta:
        model = models.Status

    id = factory.LazyFunction(lambda : fake.random_int(min=100000000, max=999999999))
    name = StatusNameEnum.DRAFT.value
    description = StatusDescriptionEnum.DRAFT.value

class RequestStatusSagaRecovery(factory.Factory):
    class Meta:
        model = models.RequestStatusSagaRecovery

    id = factory.LazyFunction(uuid.uuid4)
    saga_id = factory.LazyFunction(uuid.uuid4)
    request_id = factory.LazyAttribute(lambda obj: obj.request.request_id )
    previous_status_id = factory.LazyAttribute(lambda obj: obj.previous_status.id )

    previous_status = factory.SubFactory('test.factories.Status')
    request = factory.SubFactory('test.factories.LoanRequest')

class AffiliatedLoadMVP2(factory.Factory):
    class Meta:
        model = models.AffiliatedLoadMVP2

    affiliated_entity_id= factory.LazyAttribute(lambda obj: obj.affiliated_entity.id )
    loan_id = factory.LazyAttribute(lambda obj: obj.loan.request_id )
    relationship_type = AffiliatedLoadRelationTypeEnum.GUARANTOR.value

    loan = factory.SubFactory('test.factories.LoanRequest')
    affiliated_entity = factory.SubFactory('test.factories.AffiliatedEntityMVP2')

class AffiliatedEntityMVP2(factory.Factory):
    class Meta:
        model = models.AffiliatedEntityMVP2

    id = factory.LazyFunction(uuid.uuid4)
    last_name = fake.last_name()
    first_name = fake.first_name()
    patronymic_name = fake.middle_name()
    passport_number = fake.passport_number()
    birth_date = fake.date_of_birth()
    affiliation_type = AffiliationTypeEnum.founder.value
    share_percentage = fake.pydecimal(3,2,max_value=100,min_value=1)
    client_id = factory.LazyAttribute(lambda obj: obj.client.client_id )

    client = factory.SubFactory('test.factories.LoanRequest')

class LoanRequest(factory.Factory):
    class Meta:
        model = models.LoanRequest

    request_id = factory.LazyFunction(uuid.uuid4)
    main_request_id = fake.random_int(min=1000000,max=10000000)
    create_date = fake.date_time()
    amount = fake.pydecimal(10,2)
    term_months = fake.random_int(min=2,max=100)
    purpose_id = factory.LazyAttribute(lambda obj: obj.purpose.id )
    manager_id = factory.LazyFunction(uuid.uuid4)
    close_date = fake.date_time()
    status_id = factory.LazyAttribute(lambda obj: obj.status.id )
    pledge_id = factory.LazyAttribute(lambda obj: obj.pledge.id )
    comment = fake.text(max_nb_chars=200)
    client_id = factory.LazyFunction(uuid.uuid4)
    name_client = fake.name_nonbinary()
    form_ownership = LoanRequestFormOwnershipEnum.other.value
    inn_client = fake.individuals_inn()
    ogrn_client = fake.word()
    okved_client = fake.word()
    cur_account_id = factory.LazyFunction(uuid.uuid4)

    purpose = factory.SubFactory(Purpose)
    status = factory.SubFactory(Status)
    pledge = factory.SubFactory(Pledge)


async def get_all_fakes():
    factories_list = [
        Pledge,
        SubRequest,
        DocumentTemplates,
        Purpose,
        Status,
        RequestStatusSagaRecovery,
        AffiliatedLoadMVP2,
        AffiliatedEntityMVP2,
        LoanRequest,
    ]

    return [i.create() for i in factories_list]
