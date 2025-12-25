package aston.lab.loanrequest.demo.controller

import aston.lab.loanrequest.api.LoanRequestApi
import aston.lab.loanrequest.demo.dto.LoanRequestFilterPageDto
import aston.lab.loanrequest.demo.service.LoanRequestService
import aston.lab.loanrequest.dto.*
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@RestController
@RequestMapping("/api/v1.0/loanrequest-service")
class LoanRequestController(private val loanRequestService: LoanRequestService) : LoanRequestApi {

    override fun createLoanRequest(loanRequestDto: LoanRequestDto): ResponseEntity<MessageResponseDto> {
        return ResponseEntity(loanRequestService.createLoanRequest(loanRequestDto), HttpStatus.CREATED)
    }

    override fun getSubRequests(requestId: UUID): ResponseEntity<SubRequestsResponseDto> {
        return ResponseEntity.ok(loanRequestService.getSubRequests(requestId))
    }

    override fun getLoanRequest(requestId: UUID): ResponseEntity<LoanRequestInfoResponseDto> {
        return ResponseEntity.ok(loanRequestService.getLoanRequest(requestId))
    }

    override fun changeRequestStatusToDeleted(requestId: UUID): ResponseEntity<ChangeLoanRequestStatusResponseDto> {
        return ResponseEntity.ok(loanRequestService.changeRequestStatusToDeleted(requestId))
    }

    override fun changeLoanRequestStatuses(changeStatusesRequestDto: ChangeStatusesRequestDto): ResponseEntity<Unit> {
        loanRequestService.changeLoanRequestStatuses(changeStatusesRequestDto)
        return ResponseEntity.ok().build()
    }

    override fun getLoanRequestsByClientId(
        clientId: UUID, statusId: Int?
    ): ResponseEntity<List<LoanRequestLimitResponseDto>> {
        return ResponseEntity.ok(loanRequestService.getLoanRequestsInfoByClientId(clientId, statusId))
    }

    override fun changeRequestsStatus(changeStatusRequestDto: ChangeStatusRequestDto): ResponseEntity<MessageResponseDto> {
        return ResponseEntity.ok(loanRequestService.changeRequestsStatus(changeStatusRequestDto))
    }

    override fun editLoanRequest(
        @PathVariable("requestId") requestId: UUID,
        @RequestBody editRequestDto: EditRequestDto
    ): ResponseEntity<EditResponseDto> {
        return ResponseEntity.ok(loanRequestService.editLoanRequest(requestId, editRequestDto))
    }

    override fun sendLoanRequestForReview(requestId: UUID): ResponseEntity<LoanRequestUnderReviewResponseDto> {
        return ResponseEntity.ok(loanRequestService.sendRequestOnReview(requestId))
    }

    override fun getInformationPaginationLoanRequest(
        mainRequestId: String?,
        nameClient: String?,
        @RequestParam(required = false)
        innClient: String?,
        amount: BigDecimal?,
        termMonths: Int?,
        purposeId: Int?,
        statusId: Int?,
        createDateFrom: LocalDate?,
        createDateTo: LocalDate?,
        @RequestParam(required = false, defaultValue = "1")
        page: Int,
        @RequestParam(required = false, defaultValue = "20")
        pageSize: Int
    ): ResponseEntity<PaginationLoanRequestResponseDto> {
        require(pageSize in listOf(20, 40, 60)) {
            "pageSize может быть только 20, 40 или 60"
        }

        val filter = LoanRequestFilterPageDto(
            mainRequestId = mainRequestId,
            nameClient = nameClient,
            innClient = innClient,
            amount = amount,
            termMonths = termMonths,
            purposeId = purposeId,
            statusId = statusId,
            createDateFrom = createDateFrom,
            createDateTo = createDateTo,
            page = page,
            pageSize = pageSize
        )

        return ResponseEntity.ok(loanRequestService.getLoanDealsWithFilterAndPagination(filter))
    }

}
