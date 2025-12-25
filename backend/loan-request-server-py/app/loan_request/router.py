from fastapi import APIRouter
from app.loan_request.routers.receiving_information import router as receiving_information_router_ep48
from app.loan_request.routers.transfer_of_purpose import router as transfer_purpose_list_ep412
from app.loan_request.routers.transfer_of_pledges import router as transfer_pledge_list_ep413
from app.loan_request.routers.submitting_an_application import router as submitting_application_ep47

router = APIRouter(prefix='/api/v1.0/loanrequest-service')


router.include_router(add_remove_subrequest_router)
router.include_router(receiving_information_router_ep48)
router.include_router(transfer_purpose_list_ep412)
router.include_router(transfer_pledge_list_ep413)
router.include_router(submitting_application_ep47)
