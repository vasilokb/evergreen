package aston.lab.loandealserver.controller

import aston.lab.loandealserver.api.LoanDealApi
import aston.lab.loandealserver.dto.AgreementStatusUpdate
import aston.lab.loandealserver.dto.ChangeLoanDealRequestDto
import aston.lab.loandealserver.dto.ChangeLoanDealResponseDto
import aston.lab.loandealserver.dto.ChangeLoanDealStatusRequestDto
import aston.lab.loandealserver.dto.ChangeLoanDealStatusResponseDto
import aston.lab.loandealserver.dto.CheckDealsExistenceResponseDto
import aston.lab.loandealserver.dto.GetInfoLoanDealResponseDto
import aston.lab.loandealserver.dto.GetLoanDealInfoResponseDto
import aston.lab.loandealserver.dto.GetLoanDealResponseDto
import aston.lab.loandealserver.dto.GetLoanDealsByInnClientRequestDto
import aston.lab.loandealserver.dto.GetLoanDealsResponseDto
import aston.lab.loandealserver.dto.GetUploadedDealDocumentResponceDto
import aston.lab.loandealserver.dto.LoanDealAutofillResponseDto
import aston.lab.loandealserver.dto.LoanDealDto
import aston.lab.loandealserver.dto.LoanDealResponseDto
import aston.lab.loandealserver.dto.LoanDealUpdateStatusResponseDto
import aston.lab.loandealserver.dto.LoanDealsFilterAndPageDto
import aston.lab.loandealserver.dto.SendDealForApprovalRequestDto
import aston.lab.loandealserver.dto.SendDealForApprovalResponseDto
import aston.lab.loandealserver.service.LoanDealService
import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Pattern
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@Validated
class LoanDealController(private val loanDealService: LoanDealService) : LoanDealApi {

    override fun createLoanDeal(
        @Valid @RequestBody loanDealDto: LoanDealDto
    ): ResponseEntity<LoanDealResponseDto> {

        return loanDealService.createLoanRequest(loanDealDto).let {
            ResponseEntity.status(HttpStatus.CREATED).body(it)
        }
    }

    override fun setLoanDealParamsById(
        @PathVariable dealId: UUID,
        @RequestBody @Valid requestDto: ChangeLoanDealRequestDto
    ): ResponseEntity<ChangeLoanDealResponseDto> {

        return loanDealService.updateDealParams(dealId, requestDto).let {
            ResponseEntity.status(HttpStatus.OK).body(it)
        }
    }

    override fun updateAgreementStatus(
        @PathVariable("deal_id") dealId: UUID,
        @Valid @RequestBody agreementStatusUpdate: AgreementStatusUpdate
    ): ResponseEntity<LoanDealUpdateStatusResponseDto> {

        return loanDealService.updateAgreementStatus(dealId, agreementStatusUpdate).let {
            ResponseEntity.status(HttpStatus.OK).body(it)
        }
    }

    override fun sendLoanDealForApproval(
        @Valid @RequestBody requestDto: SendDealForApprovalRequestDto
    ): ResponseEntity<SendDealForApprovalResponseDto> {

        return loanDealService.sendDealForApproval(requestDto).let {
            ResponseEntity.status(HttpStatus.OK).body(it)
        }
    }

    override fun changeLoanDealStatus(
        @PathVariable dealId: UUID,
        @Valid @RequestBody requestDto: ChangeLoanDealStatusRequestDto
    ): ResponseEntity<ChangeLoanDealStatusResponseDto> {
        return loanDealService.changeLoanDealStatus(dealId, requestDto).let {
            ResponseEntity.status(HttpStatus.OK).body(it)
        }
    }

    override fun getLoanDealsByInnClient(
        @RequestBody getLoanDealsByInnClientRequestDto: @Valid GetLoanDealsByInnClientRequestDto
    ): ResponseEntity<List<GetLoanDealResponseDto>> {
        return ResponseEntity.ok(
            loanDealService.getLoanDealsByInnClient(getLoanDealsByInnClientRequestDto.innClient)
        )
    }

    override fun getLoanDealAutofill(
        @RequestParam dealId: String
    ): ResponseEntity<LoanDealAutofillResponseDto> {
        return loanDealService.getLoanDealAutofill(dealId).let {
            ResponseEntity.status(HttpStatus.OK).body(it)
        }
    }

    override fun getLoanDealsWithFilterAndPagination(
        creditNumber: String?,
        nameClient: String?,
        @Pattern(regexp = """^[0-9]{10}$|^[0-9]{12}$""")
        @RequestParam(required = false)
        innClient: String?,
        approvedAmount: BigDecimal?,
        takenAmount: BigDecimal?,
        approvedRate: BigDecimal?,
        termTranche: Int?,
        createDateFrom: OffsetDateTime?,
        createDateTo: OffsetDateTime?,
        remainingAmount: BigDecimal?,
        @Pattern(regexp = "FORMATION|REJECTED_BY_CLIENT|ISSUED")
        @RequestParam(required = false)
        status: String?,
        agreement: Boolean?,
        @Pattern(regexp = "AGREED|APPROVAL_PROCESS|NOT_AGREED")
        @RequestParam(required = false)
        agreementStatus: String?,
        @Min(1) @RequestParam(required = false, defaultValue = "1") page: Int,
        @RequestParam(required = false, defaultValue = "20") pageSize: Int,
        @Pattern(regexp = "creditNumber|nameClient|innClient|createDate")
        @RequestParam(required = false, defaultValue = "createDate")
        sortBy: String,
        @Pattern(regexp = "asc|desc")
        @RequestParam(required = false, defaultValue = "desc")
        sortDirection: String
    ): ResponseEntity<GetLoanDealsResponseDto> {

        require(pageSize in listOf(20, 40, 60))
        val filter =
            LoanDealsFilterAndPageDto(
                creditNumber = creditNumber,
                nameClient = nameClient,
                innClient = innClient,
                approvedAmount = approvedAmount,
                takenAmount = takenAmount,
                approvedRate = approvedRate,
                termTranche = termTranche,
                createDateFrom = createDateFrom,
                createDateTo = createDateTo,
                remainingAmount = remainingAmount,
                status = status,
                agreement = agreement,
                agreementStatus = agreementStatus,
                page = page,
                pageSize = pageSize,
                sortBy = sortBy,
                sortDirection = sortDirection
            )
        return ResponseEntity.ok(loanDealService.getLoanDealsWithFilterAndPagination(filter))
    }

    override fun getLoanDealsByUUIDClient(
        dealId: String
    ): ResponseEntity<GetInfoLoanDealResponseDto> {
        return ResponseEntity.ok(loanDealService.getInfoLoanDealClient(dealId))
    }

    override fun checkDealsExistence(
        currAccId: UUID
    ): ResponseEntity<CheckDealsExistenceResponseDto> {
        return ResponseEntity.ok(loanDealService.checkDealsExistence(currAccId))
    }

    override fun getUploadedDealDocument(
        dealId: UUID,
        documentId: UUID
    ): ResponseEntity<GetUploadedDealDocumentResponceDto> {
        return ResponseEntity.ok(loanDealService.getUploadedDealDocument(dealId, documentId))
    }

    override fun getLoanDealInfo(dealId: UUID): ResponseEntity<GetLoanDealInfoResponseDto> {
        return ResponseEntity.ok(loanDealService.getLoanDealInfo(dealId))
    }
}
