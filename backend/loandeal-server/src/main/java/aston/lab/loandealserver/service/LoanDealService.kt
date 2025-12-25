package aston.lab.loandealserver.service

import aston.lab.loandealserver.dto.AgreementStatusUpdate
import aston.lab.loandealserver.dto.ChangeLoanDealRequestDto
import aston.lab.loandealserver.dto.ChangeLoanDealResponseDto
import aston.lab.loandealserver.dto.ChangeLoanDealStatusRequestDto
import aston.lab.loandealserver.dto.ChangeLoanDealStatusResponseDto
import aston.lab.loandealserver.dto.CheckDealsExistenceResponseDto
import aston.lab.loandealserver.dto.GetInfoLoanDealResponseDto
import aston.lab.loandealserver.dto.GetLoanDealInfoResponseDto
import aston.lab.loandealserver.dto.GetLoanDealResponseDto
import aston.lab.loandealserver.dto.GetLoanDealsResponseDto
import aston.lab.loandealserver.dto.GetUploadedDealDocumentResponceDto
import aston.lab.loandealserver.dto.LoanDealAutofillResponseDto
import aston.lab.loandealserver.dto.LoanDealDto
import aston.lab.loandealserver.dto.LoanDealResponseDto
import aston.lab.loandealserver.dto.LoanDealUpdateStatusResponseDto
import aston.lab.loandealserver.dto.LoanDealsFilterAndPageDto
import aston.lab.loandealserver.dto.SendDealForApprovalRequestDto
import aston.lab.loandealserver.dto.SendDealForApprovalResponseDto
import java.util.UUID

interface LoanDealService {

    fun createLoanRequest(loanDealDto: LoanDealDto): LoanDealResponseDto

    fun sendDealForApproval(
        requestDto: SendDealForApprovalRequestDto
    ): SendDealForApprovalResponseDto

    fun updateAgreementStatus(
        dealId: UUID,
        agreementStatusUpdate: AgreementStatusUpdate
    ): LoanDealUpdateStatusResponseDto

    fun getLoanDealsByInnClient(innClient: String): List<GetLoanDealResponseDto>

    fun updateDealParams(
        dealId: UUID,
        requestDto: ChangeLoanDealRequestDto
    ): ChangeLoanDealResponseDto

    fun changeLoanDealStatus(
        dealId: UUID,
        requestDto: ChangeLoanDealStatusRequestDto
    ): ChangeLoanDealStatusResponseDto

    fun getLoanDealAutofill(dealId: String): LoanDealAutofillResponseDto

    fun getLoanDealsWithFilterAndPagination(
        filter: LoanDealsFilterAndPageDto
    ): GetLoanDealsResponseDto

    fun getInfoLoanDealClient(dealId: String): GetInfoLoanDealResponseDto

    fun checkDealsExistence(currAccId: UUID): CheckDealsExistenceResponseDto

    fun getUploadedDealDocument(dealId: UUID, documentId: UUID): GetUploadedDealDocumentResponceDto

    fun getLoanDealInfo(dealId: UUID): GetLoanDealInfoResponseDto
}
