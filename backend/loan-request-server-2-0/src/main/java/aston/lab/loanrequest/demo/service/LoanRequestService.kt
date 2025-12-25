package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.dto.LoanRequestFilterPageDto
import aston.lab.loanrequest.dto.*
import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto
import java.util.*

interface LoanRequestService {

    fun createLoanRequest(loanRequestDto: LoanRequestDto): MessageResponseDto

    fun changeRequestsStatus(changeStatusRequestDto: ChangeStatusRequestDto): MessageResponseDto

    fun getLoanRequest(requestId: UUID): LoanRequestInfoResponseDto

    fun changeLoanRequestStatuses(changeStatusesRequestDto: ChangeStatusesRequestDto)

    fun getLoanRequestsInfoByClientId(clientID: UUID, statusId: Int?): List<LoanRequestLimitResponseDto>

    fun getSubRequests(requestId: UUID): SubRequestsResponseDto

    fun changeRequestStatusToDeleted(requestId: UUID): ChangeLoanRequestStatusResponseDto

    fun editLoanRequest(requestId: UUID, editRequestDto: EditRequestDto): EditResponseDto

    fun downloadPdfFile(requestId: UUID): ByteArray

    fun getLoanDealsWithFilterAndPagination(loanRequestDto: LoanRequestFilterPageDto): PaginationLoanRequestResponseDto

    fun sendRequestOnReview(requestId: UUID): LoanRequestUnderReviewResponseDto
}
