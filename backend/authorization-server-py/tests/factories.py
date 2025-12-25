import asyncio
import factory
import uuid
from app.auth import models
from faker import Faker

from app.enums import StatusEnum, TypeEnum, RoleEnum, PositionEnum

fake = Faker("ru_RU")


class PositionFactory(factory.Factory):
    class Meta:
        model = models.Position

    id = factory.LazyFunction(uuid.uuid4)
    name = PositionEnum.MANAGER.value
    is_deleted = factory.LazyFunction(fake.boolean)


class AccountRoleFactory(factory.Factory):
    class Meta:
        model = models.AccountRole

    id = factory.LazyFunction(uuid.uuid4)
    account_id = factory.LazyAttribute(lambda x: x.account.id)
    role_id = factory.LazyAttribute(lambda x: x.role.id)
    is_default = factory.LazyFunction(fake.boolean)
    created_at = factory.LazyFunction(fake.date_time)
    updated_at = factory.LazyFunction(fake.date_time)
    is_deleted = factory.LazyFunction(fake.boolean)
    updated_by = factory.LazyFunction(uuid.uuid4)
    role = factory.SubFactory('tests.factories.RoleFactory')
    account = factory.SubFactory('tests.factories.AccountFactory')


class PasswordHistoryFactory(factory.Factory):
    class Meta:
        model = models.PasswordHistory

    id = factory.LazyFunction(uuid.uuid4)
    account_id = factory.LazyAttribute(lambda x: x.account.id)
    password_old = factory.LazyFunction(fake.password)
    created_at = factory.LazyFunction(fake.date_time)

    account = factory.SubFactory('tests.factories.AccountFactory')


class LoginAttemptFactory(factory.Factory):
    class Meta:
        model = models.LoginAttempt

    id = factory.LazyFunction(uuid.uuid4)
    account_id = factory.LazyAttribute(lambda o: o.account.id)
    auth_source_id = factory.LazyAttribute(lambda o: o.auth_source.id)
    attempt_time = factory.LazyFunction(fake.date_time)
    is_successful = factory.LazyFunction(fake.boolean)
    failure_reason = factory.LazyFunction(lambda : ' '.join(fake.words()))
    failed_attempts = 551
    locked_until = factory.LazyFunction(fake.date_time)
    is_deleted = factory.LazyFunction(fake.boolean)

    account = factory.SubFactory('tests.factories.AccountFactory')
    auth_source = factory.SubFactory('tests.factories.AuthSourceFactory')


class RevokedTokenFactory(factory.Factory):
    class Meta:
        model = models.RevokedToken

    id = factory.LazyFunction(uuid.uuid4)
    created_at = factory.LazyFunction(fake.date_time)
    ttl = factory.LazyFunction(fake.date_time)


class AuthSourceFactory(factory.Factory):
    class Meta:
        model = models.AuthSource

    id = factory.LazyFunction(uuid.uuid4)
    employee_id = factory.LazyAttribute(lambda o: o.employee.employee_id)
    jti = factory.LazyFunction(uuid.uuid4)
    device_id = factory.LazyFunction(uuid.uuid4)
    ip_address = factory.LazyFunction(fake.ipv4)
    user_agent = factory.LazyFunction(fake.user_agent)
    created_at = factory.LazyFunction(fake.date_time)
    last_auth_time = factory.LazyFunction(fake.date_time)
    is_revoked = factory.LazyFunction(fake.boolean)
    is_deleted = factory.LazyFunction(fake.boolean)
    employee = factory.SubFactory('tests.factories.AccountFactory')

class RefreshTokenFactory(factory.Factory):
    class Meta:
        model = models.RefreshToken

    id = factory.LazyFunction(uuid.uuid4)
    account_id = factory.LazyAttribute(lambda o: o.account.id)
    access_jti = factory.LazyFunction(uuid.uuid4)
    token_hash = factory.LazyFunction(fake.sha256)
    active_value = RoleEnum.ADMIN.value
    expiration = factory.LazyFunction(fake.date_time)
    is_revoked = factory.LazyFunction(fake.boolean)
    created_at = factory.LazyFunction(fake.date_time)
    updated_at = factory.LazyFunction(fake.date_time)
    is_deleted = factory.LazyFunction(fake.boolean)
    account = factory.SubFactory('tests.factories.AccountFactory')

class RoleFactory(factory.Factory):
    class Meta:
        model = models.Role

    id = factory.LazyFunction(fake.random_int)
    name = RoleEnum.ADMIN.value
    created_at = factory.LazyFunction(fake.date_time)
    updated_at = factory.LazyFunction(fake.date_time)
    is_deleted = factory.LazyFunction(fake.boolean)



class AccountFactory(factory.Factory):
    class Meta:
        model = models.Account

    id = factory.LazyFunction(uuid.uuid4)
    employee_id = factory.LazyFunction(uuid.uuid4)
    login = factory.LazyFunction(lambda : ' '.join(fake.words()))
    password = factory.LazyFunction(fake.password)
    status = StatusEnum.ACTIVE.value
    type = TypeEnum.CLIENT.value
    is_default = factory.LazyFunction(fake.boolean)
    created_at = factory.LazyFunction(fake.date_time)
    updated_at = factory.LazyFunction(fake.date_time)
    is_deleted = factory.LazyFunction(fake.boolean)


def get_attr_obj(obj):
    for key, value in obj.__dict__.items():
        if not key.startswith('_'):
            print(f"{key}: {value}")


async def get_all_fakes():
    position = PositionFactory.create()
    password_history = PasswordHistoryFactory.create()
    role = RoleFactory.create()
    account = AccountFactory.create()
    login_attempt = LoginAttemptFactory.create()
    account_role = AccountRoleFactory.create()
    revoked_token = RevokedTokenFactory.create()
    refresh_token = RefreshTokenFactory.create()
    auth_source = AuthSourceFactory.create()

    return [
        position,
        password_history,
        role,
        account,
        login_attempt,
        account_role,
        revoked_token,
        refresh_token,
        auth_source,
    ]


if __name__ == '__main__':
    fakes = asyncio.run(get_all_fakes())
    get_attr_obj(fakes[3])
