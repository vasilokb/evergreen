package aston.lab.loanrequest.demo.service.impl

import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.data.repository.LoanStatusRepository
import aston.lab.loanrequest.demo.data.repository.SubRequestRepository
import aston.lab.loanrequest.demo.data.specification.SpecificationForFilterPagination
import aston.lab.loanrequest.demo.dto.LoanRequestFilterPageDto
import aston.lab.loanrequest.demo.exception.FilteredDataNotFoundException
import aston.lab.loanrequest.demo.exception.LoanRequestStatusChangeException
import aston.lab.loanrequest.demo.exception.RequestNotFoundException
import aston.lab.loanrequest.demo.integration.limit.dto.request.LimitRequestLoanRequestIds
import aston.lab.loanrequest.demo.integration.limit.dto.response.LimitInfoResponseDto
import aston.lab.loanrequest.demo.integration.limit.service.LimitService
import aston.lab.loanrequest.demo.integration.orchestrator.dto.LoanRequestApprovalRequestDto
import aston.lab.loanrequest.demo.integration.orchestrator.service.OrchestratorService
import aston.lab.loanrequest.demo.service.*
import aston.lab.loanrequest.demo.service.mapper.LoanRequestDtoMapper
import aston.lab.loanrequest.demo.service.mapper.LoanRequestLimitResponseDtoMapper
import aston.lab.loanrequest.demo.service.mapper.UpdatedDataDtoMapper
import aston.lab.loanrequest.dto.*
import jakarta.persistence.EntityNotFoundException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.MessageSource
import org.springframework.data.domain.PageRequest
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.OffsetDateTime
import java.util.*


@Service
class LoanRequestServiceImpl(
    private val loanPurposeService: LoanPurposeService,
    private val loanStatusService: LoanStatusService,
    private val loanPledgeService: LoanPledgeService,
    private val limitService: LimitService,
    private val orchestratorService: OrchestratorService,
    private val loanRequestRepository: LoanRequestRepository,
    private val updatedDataDtoMapper: UpdatedDataDtoMapper,
    private val loanRequestDtoMapper: LoanRequestDtoMapper,
    private val loanStatusRepository: LoanStatusRepository,
    private val subRequestRepository: SubRequestRepository,
    private val loanRequestLimitResponseDtoMapper: LoanRequestLimitResponseDtoMapper,
    private val clock: Clock,
    private val messageSource: MessageSource,
    private val loanDocumentService: LoanDocumentService
) : LoanRequestService {

    companion object {
        private val log: Logger = LoggerFactory.getLogger(LoanRequestServiceImpl::class.java)
    }

    @Transactional
    override fun createLoanRequest(loanRequestDto: LoanRequestDto): MessageResponseDto {
        val pledge: LoanPledge = loanPledgeService.getPledgeByName(loanRequestDto.pledge)
        val purpose: LoanPurpose = loanPurposeService.getPurposeByName(loanRequestDto.purpose)
        val loanRequest: LoanRequest = loanRequestDtoMapper.toEntity(loanRequestDto, pledge, purpose)
        loanRequestRepository.save(loanRequest)
        return MessageResponseDto("Заявка успешно создана")
    }

    @Transactional(readOnly = true)
    override fun getLoanRequest(requestId: UUID): LoanRequestInfoResponseDto {
        val loanRequest = loanRequestRepository.findByRequestId(requestId)
            ?: throw EntityNotFoundException(
                messageSource.getMessage(
                    "loanRequest.not.found",
                    arrayOf(requestId),
                    Locale.getDefault()
                )
            )
        val hasSubRequests = subRequestRepository.existsByMainRequestRequestId(requestId)
        return loanRequestDtoMapper.toLoanRequestInfoResponseDto(loanRequest, hasSubRequests)
    }

    @Transactional
    override fun changeRequestStatusToDeleted(requestId: UUID): ChangeLoanRequestStatusResponseDto {
        val loanRequest = loanRequestRepository.findById(requestId)
            .orElseThrow {
                RequestNotFoundException(
                    messageSource.getMessage(
                        "loanRequest.not.found",
                        arrayOf(requestId),
                        Locale.getDefault()
                    )
                )
            }

        if (loanRequest.status != loanStatusService.getStatusByName(Status.DRAFT.toString())) {
            throw LoanRequestStatusChangeException("Некорректный запрос, заявка не находится в статусе 'Черновик'")
        }

        loanRequest.status = loanStatusService.getStatusByName(Status.DELETED.toString())
        loanRequestRepository.save(loanRequest)

        return ChangeLoanRequestStatusResponseDto(
            message = "Статус заявки успешно изменен"
        )
    }

    override fun changeLoanRequestStatuses(changeStatusesRequestDto: ChangeStatusesRequestDto) {
        val loanRequests: List<LoanRequest> = loanRequestRepository.findAllById(changeStatusesRequestDto.loanRequestId)

        if (loanRequests.size != changeStatusesRequestDto.loanRequestId.size) {
            val loanRequestMap: Map<UUID?, LoanRequest> = loanRequests.associateBy { it.requestId }
            val notFoundIds: List<UUID> = changeStatusesRequestDto.loanRequestId.filter { it !in loanRequestMap }
            throw EntityNotFoundException("Одна или несколько заявок не найдены: $notFoundIds")
        }

        val loanStatus: LoanStatus = loanStatusRepository.findById(changeStatusesRequestDto.statusId).get()

        loanRequestRepository.saveAll(
            loanRequests.map { it.apply { status = loanStatus } }
        )
    }

    override fun getLoanRequestsInfoByClientId(clientID: UUID, statusId: Int?): List<LoanRequestLimitResponseDto> {
        val loanRequests: List<LoanRequest> = when (statusId) {
            null -> loanRequestRepository.findByClientId(clientID)
            else -> {
                loanRequestRepository.findByClientIdAndStatusId(clientID, statusId)
            }
        }

        val loanRequestIds = LimitRequestLoanRequestIds(
            loanRequests.takeIf { it.isNotEmpty() }
                ?.mapNotNull { it.requestId }
                ?.takeIf { it.isNotEmpty() }
                ?: throw EntityNotFoundException()
        )

        val limitsByLoanRequestId: Map<UUID, LimitInfoResponseDto> =
            limitService.getLimitInfoByLoanRequestIds(loanRequestIds)
                .associateBy { it.loanRequestId }

        return loanRequests.map { loanRequest ->
            val limit = loanRequest.requestId?.let { limitsByLoanRequestId[it] }
            loanRequestLimitResponseDtoMapper.toDto(loanRequest, limit)
        }

    }

    @Transactional
    override fun changeRequestsStatus(changeStatusRequestDto: ChangeStatusRequestDto): MessageResponseDto {
        val loanRequestIds = changeStatusRequestDto.requests.map { it.requestId }
        val loanRequests = loanRequestRepository.findByRequestIdIn(loanRequestIds)

        if (loanRequests.isEmpty() || loanRequestIds.size != loanRequests.size) {
            throw EntityNotFoundException()
        }

        val statusIds = changeStatusRequestDto.requests.map { it.statusId }.distinct()
        val statuses = loanStatusRepository.findByIdIn(statusIds)

        changeStatusRequestDto.requests.forEach { changeStatusItem ->
            val loanRequest = loanRequests.associateBy { it.requestId }[changeStatusItem.requestId]!!
            val status = statuses.associateBy { it.id }[changeStatusItem.statusId]
                ?: throw EntityNotFoundException()

            when (status.name) {
                Status.REJECTED_BY_BANK_INITIATIVE.name,
                Status.REJECTED_BY_CLIENT_INITIATIVE.name -> {
                    loanRequest.status = status
                    loanRequest.closeDate = OffsetDateTime.now(clock)
                }

                else -> {
                    loanRequest.status = status
                }
            }
        }

        loanRequestRepository.saveAll(loanRequests)

        return MessageResponseDto(
            when {
                loanRequests.size > 1
                    -> "Статусы заявок успешно изменены"

                else
                    -> "Статус заявки успешно изменен"
            }
        )
    }

    override fun getSubRequests(requestId: UUID): SubRequestsResponseDto {
        val subRequestItems = subRequestRepository.findByMainRequestRequestId(requestId)
            .filter { it.isNotEmpty() }
            .orElseThrow { EntityNotFoundException() }

        return SubRequestsResponseDto(requestId.toString(), subRequestItems.map { loanRequestDtoMapper.toSubRequestItemResponseDto(it) })

    }


    @Transactional
    override fun editLoanRequest(requestId: UUID, editRequestDto: EditRequestDto): EditResponseDto =
        loanRequestRepository.findByIdOrNull(requestId)
            ?.also { loanRequest ->
                loanRequest.apply {
                    amount = editRequestDto.amount
                    comment = editRequestDto.comment
                    pledge = loanPledgeService.getPledgeById(editRequestDto.pledgeId)
                    purpose = loanPurposeService.getPurposeById(editRequestDto.purposeId)
                    termMonths = editRequestDto.termMonths.toShort()
                }
            }
            ?.let { loanRequestRepository.save(it) }
            ?.let { savedLoanRequest ->
                EditResponseDto(
                    message = "Loan request updated successfully.",
                    updatedData = updatedDataDtoMapper.toDto(savedLoanRequest)
                )
            }
            ?: throw RequestNotFoundException("Сервер не может найти данные согласно запросу")

    @Transactional(readOnly = true)
    override fun downloadPdfFile(requestId: UUID): ByteArray {
        val loanRequest = loanRequestRepository.findById(requestId)
            .orElseThrow { EntityNotFoundException("Документ с ID $requestId не найден") }

        return loanDocumentService.generateLoanRequestProfilePdf(loanRequest)
    }

    @Transactional(readOnly = true)
    override fun getLoanDealsWithFilterAndPagination(loanRequestDto: LoanRequestFilterPageDto): PaginationLoanRequestResponseDto {
        val spec = Specification
            .where(SpecificationForFilterPagination.mainRequestIdEquals(loanRequestDto.mainRequestId))
            .and(SpecificationForFilterPagination.nameClientEquals(loanRequestDto.nameClient))
            .and(SpecificationForFilterPagination.innClientEquals(loanRequestDto.innClient))
            .and(SpecificationForFilterPagination.amountEquals(loanRequestDto.amount))
            .and(SpecificationForFilterPagination.termMonthsEquals(loanRequestDto.termMonths))
            .and(SpecificationForFilterPagination.purposeIdEquals(loanRequestDto.purposeId))
            .and(
                SpecificationForFilterPagination.createdDateRange(
                    loanRequestDto.createDateFrom,
                    loanRequestDto.createDateTo
                )
            )
            .and(SpecificationForFilterPagination.statusIdEquals(loanRequestDto.statusId))

        val pageable = PageRequest.of(loanRequestDto.page - 1, loanRequestDto.pageSize)

        val loanRequest = loanRequestRepository.findAll(spec, pageable)

        val loanRequestResponseDto = loanRequestDtoMapper.toGetLoanRequestPageResponseDto(loanRequest)

        with(loanRequestResponseDto) {
            if (totalItems == 0) throw FilteredDataNotFoundException("Нет данных, соответствующих запросу")
        }
        return loanRequestResponseDto

    }

    @Transactional
    override fun sendRequestOnReview(requestId: UUID): LoanRequestUnderReviewResponseDto {
        val draftStatus = loanStatusService.getStatusByName(Status.DRAFT)
        val underReviewStatus = loanStatusService.getStatusByName(Status.UNDER_REVIEW)

        val loanRequest = loanRequestRepository.findById(requestId)
            .orElseThrow { RequestNotFoundException("Сервер не может найти данные согласно запросу.") }

        if (loanRequest.status != draftStatus) {
            throw LoanRequestStatusChangeException("Некорректный запрос, заявка не находится в статусе 'DRAFT'")
        }

        loanRequest.status = underReviewStatus
        val savedLoanRequest: LoanRequest = loanRequestRepository.save(loanRequest)
        orchestratorService.startLoanRequestApproval(LoanRequestApprovalRequestDto(requestId))
        return loanRequestDtoMapper.mapToLoanRequestUnderReviewResponseDto(savedLoanRequest)
    }

}
