import uuid

import factory
from faker import Faker

from app.client import models

fake = Faker("ru_RU")


class CategoryFactory(factory.Factory):
    class Meta:
        model = models.Category

    id = factory.LazyFunction(uuid.uuid4)
    category_name = factory.Faker("word", locale="ru_RU")
    description = factory.Faker("sentence", nb_words=5, locale="ru_RU")


class OkvedFactory(factory.Factory):
    class Meta:
        model = models.Okved

    id = factory.LazyFunction(uuid.uuid4)
    code = "11.22"
    name = factory.Faker("word", locale="ru_RU")


class FormOwnershipFactory(factory.Factory):
    class Meta:
        model = models.FormOwnership

    id = factory.LazyFunction(uuid.uuid4)
    full_name = factory.Faker("company", locale="ru_RU")
    name = factory.Faker("company_suffix", locale="ru_RU")


class ClientRepresentativeFactory(factory.Factory):
    class Meta:
        model = models.ClientRepresentative

    id = factory.LazyFunction(uuid.uuid4)
    full_name = factory.Faker("name", locale="ru_RU")
    job_title = "директор"
    email = factory.LazyAttribute(lambda o: fake.email())


class BusinessVolumeFactory(factory.Factory):
    class Meta:
        model = models.BusinessVolume

    id = factory.LazyFunction(uuid.uuid4)
    category = factory.Faker(
        "random_element",
        elements=["Крупный бизнес", "Малый бизнес", "Средний бизнес"],
        locale="ru_RU",
    )


class TelNumberFactory(factory.Factory):
    class Meta:
        model = models.TelNumber

    id = factory.LazyFunction(uuid.uuid4)
    number = factory.LazyAttribute(lambda _: fake.msisdn())
    client = factory.SubFactory("app.client.factories.ClientFactory")


class ClientFactory(factory.Factory):
    class Meta:
        model = models.Client

    id = factory.LazyFunction(uuid.uuid4)
    inn = factory.LazyAttribute(lambda _: fake.unique.bothify(text="############"))
    ogrn = factory.LazyAttribute(lambda _: fake.bothify(text="###############"))

    form_ownership = factory.SubFactory(FormOwnershipFactory)
    full_name_client = factory.LazyAttribute(lambda _: fake.company())
    name_client = factory.LazyAttribute(lambda _: fake.company_suffix())

    okved = factory.SubFactory(OkvedFactory)
    business_volume = factory.SubFactory(BusinessVolumeFactory)
    cur_acc_id = factory.LazyAttribute(lambda _: fake.bothify(text="####################"))

    address_legal = factory.LazyAttribute(lambda _: fake.address().replace("\n", ", "))
    representative = factory.SubFactory(ClientRepresentativeFactory)

    manager_id = factory.LazyFunction(uuid.uuid4)
    employee_id = factory.LazyFunction(uuid.uuid4)

    revenue = None
    end_date = None
    is_active = True

    category = factory.SubFactory(CategoryFactory)


category = CategoryFactory.create()
okved = OkvedFactory.create()
form = FormOwnershipFactory.create()
rep = ClientRepresentativeFactory.create()
vol = BusinessVolumeFactory.create()


def get_attr_obj(obj):
    for key, value in obj.__dict__.items():
        if not key.startswith('_'):
            print(f"{key}: {value}")


print(get_attr_obj(form))
