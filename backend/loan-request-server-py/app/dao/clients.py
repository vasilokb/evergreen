from app.dao.base import BaseDAO
from app.loan_request.models import LoanRequest, SubRequest, Purpose, Pledge, Status


class LoanRequestDAO(BaseDAO[LoanRequest]):
    model = LoanRequest

class SubRequestDAO(BaseDAO[SubRequest]):
    model = SubRequest

class PurposeDAO(BaseDAO[Purpose]):
    model = Purpose


class PledgeDAO(BaseDAO[Pledge]):
    model = Pledge

class StatusDAO(BaseDAO[Status]):
    model = Status