package aston.lab.loandealserver.service.impl

import aston.lab.loandealserver.common.MessageKeys
import aston.lab.loandealserver.data.constant.AgreementStatus
import aston.lab.loandealserver.data.constant.Status
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.data.repository.CurAccRepository
import aston.lab.loandealserver.data.repository.DealLimitRepository
import aston.lab.loandealserver.data.repository.DealRequestRepository
import aston.lab.loandealserver.data.repository.DocumentTemplatesRepository
import aston.lab.loandealserver.data.repository.LoanDealRepository
import aston.lab.loandealserver.data.specification.LoanDealSpecification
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
import aston.lab.loandealserver.exception.CurAccNotFoundException
import aston.lab.loandealserver.exception.InvalidUuidException
import aston.lab.loandealserver.exception.LoanDealNotFoundException
import aston.lab.loandealserver.integration.kafka.producer.DealApprovalNotificationProducerService
import aston.lab.loandealserver.service.LoanDealService
import aston.lab.loandealserver.service.mapper.CurAccDtoMapper
import aston.lab.loandealserver.service.mapper.DealLimitDtoMapper
import aston.lab.loandealserver.service.mapper.DealRequestDtoMapper
import aston.lab.loandealserver.service.mapper.DocumentTemplateDtoMapper
import aston.lab.loandealserver.service.mapper.LoanDealAutofillMapper
import aston.lab.loandealserver.service.mapper.LoanDealDtoMapper
import aston.lab.loandealserver.service.mapper.util.RegexUuidUtil
import jakarta.persistence.EntityNotFoundException
import java.util.Locale
import java.util.UUID
import org.springframework.context.MessageSource
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class LoanDealServiceImpl(
    private val loanDealRepository: LoanDealRepository,
    private val dealRequestRepository: DealRequestRepository,
    private val dealLimitRepository: DealLimitRepository,
    private val documentTemplatesRepository: DocumentTemplatesRepository,
    private val curAccRepository: CurAccRepository,
    private val loanDealDtoMapper: LoanDealDtoMapper,
    private val dealRequestDtoMapper: DealRequestDtoMapper,
    private val dealLimitDtoMapper: DealLimitDtoMapper,
    private val loanDealAutofillMapper: LoanDealAutofillMapper,
    private val curAccDtoMapper: CurAccDtoMapper,
    private val kafkaProducerService: DealApprovalNotificationProducerService,
    private val messageSource: MessageSource,
    private val documentTemplateDtoMapper: DocumentTemplateDtoMapper,
) : LoanDealService {

    private val UUID_PATTERN =
        Regex("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")

    @Transactional
    override fun createLoanRequest(loanDealDto: LoanDealDto): LoanDealResponseDto {
        val loanDeal = loanDealDtoMapper.toEntity(loanDealDto).apply {
            dealRequest = dealRequestRepository.save(
                dealRequestDtoMapper.toEntity(loanDealDto)
            )
            dealLimit = dealLimitRepository.save(
                dealLimitDtoMapper.toEntity(loanDealDto)
            )
            curAcc = curAccRepository.save(
                curAccDtoMapper.toEntity(loanDealDto)
            )
        }

        val saved = loanDealRepository.save(loanDeal)

        return LoanDealResponseDto(
            saved.dealId.toString(),
            messageSource.getMessage(
                MessageKeys.LOAN_DEAL_CREATE_SUCCESS,
                null,
                Locale.getDefault()
            )
        )
    }

    @Transactional
    override fun sendDealForApproval(
        requestDto: SendDealForApprovalRequestDto
    ): SendDealForApprovalResponseDto {
        val loanDeal: LoanDeal =
            loanDealRepository
                .findWithDealLimitAndDealRequestByDealId(requestDto.dealId)
                .orElseThrow {
                    LoanDealNotFoundException("Сервер не может найти данные согласно запросу")
                }
        loanDeal.agreementStatus = AgreementStatus.APPROVAL_PROCESS
        val savedLoanDeal = loanDealRepository.save(loanDeal)

        kafkaProducerService.sendNotification(loanDeal)
        // todo прикрутить Event Listener для асинхронности

        return SendDealForApprovalResponseDto().apply {
            message = "Договор отправлен на согласование"
            dealId = savedLoanDeal.dealId
            agreementStatus = loanDealDtoMapper.mapAgreementStatus(loanDeal.agreementStatus)
        }
    }

    @Transactional
    override fun updateAgreementStatus(
        dealId: UUID,
        agreementStatusUpdate: AgreementStatusUpdate,
    ): LoanDealUpdateStatusResponseDto {

        val newStatus = agreementStatusUpdate.agreementStatus.name

        val deal =
            loanDealRepository.findById(dealId).orElseThrow {
                EntityNotFoundException("Сделки с id $dealId не существует")
            }

        deal.apply { agreementStatus = AgreementStatus.fromString(newStatus) }

        return loanDealDtoMapper
            .toLoanDealUpdateStatusResponseDto(loanDealRepository.save(deal))
            .apply {
                agreementStatus = newStatus
                message = "Операция успешно завершена"
            }
    }

    @Transactional(readOnly = true)
    override fun getLoanDealsByInnClient(innClient: String): List<GetLoanDealResponseDto> {

        val list: List<LoanDeal> = loanDealRepository.findByDealRequestInnClient(innClient)
        if (list.isEmpty())
            throw LoanDealNotFoundException("По указанному ИНН $innClient сделки не найдены")
        return list.map { ld -> loanDealDtoMapper.toGetLoanDealResponseDto(ld) }
    }

    @Transactional
    override fun updateDealParams(
        dealId: UUID,
        requestDto: ChangeLoanDealRequestDto
    ): ChangeLoanDealResponseDto {

        val loanDeal =
            loanDealRepository.findWithCurAccAndDealLimitByDealId(dealId).orElseThrow {
                LoanDealNotFoundException("Сервер не может найти данные согласно запросу")
            }
        val curAcc =
            curAccRepository.findById(requestDto.curAccId).orElseThrow {
                CurAccNotFoundException("Сервер не может найти данные согласно запросу")
            }
        val dealLimit = loanDeal.dealLimit

        dealLimit!!.approvedRate = requestDto.approvedRate
        loanDeal.apply {
            this.termTranche = requestDto.termTranche.toShort()
            this.curAcc = curAcc
            requestDto.comment?.let { this.comment = it }
            requestDto.agreement?.let { this.agreement = it }
        }

        loanDealRepository.save(loanDeal)

        return ChangeLoanDealResponseDto("Данные по сделке успешно изменены")
    }

    @Transactional
    override fun changeLoanDealStatus(
        dealId: UUID,
        requestDto: ChangeLoanDealStatusRequestDto,
    ): ChangeLoanDealStatusResponseDto {
        val newStatus = Status.fromString(requestDto.status.toString())
        val loanDeal: LoanDeal =
            loanDealRepository.findById(dealId).orElseThrow {
                LoanDealNotFoundException("Сервер не может найти данные согласно запросу")
            }
        loanDeal.status = Status.validateStatusChange(loanDeal.status, newStatus)
        val savedLoanDeal: LoanDeal = loanDealRepository.save(loanDeal)
        return ChangeLoanDealStatusResponseDto().apply {
            status = loanDealDtoMapper.statusFromEntityToDto(savedLoanDeal.status)
            message = "Статус договора успешно изменен"
        }
    }

    @Transactional
    override fun getLoanDealAutofill(dealId: String): LoanDealAutofillResponseDto {
        if (!UUID_PATTERN.matches(dealId)) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Неверный формат UUID")
        }

        val loanDeal =
            loanDealRepository.findById(UUID.fromString(dealId)).orElseThrow {
                LoanDealNotFoundException("Сервер не может найти данные согласно запросу")
            }

        return loanDealAutofillMapper.toResponseDto(
            loanDeal,
            loanDeal.dealRequest!!,
            loanDeal.dealLimit!!
        )
    }

    @Transactional(readOnly = true)
    override fun getLoanDealsWithFilterAndPagination(
        filter: LoanDealsFilterAndPageDto,
    ): GetLoanDealsResponseDto {

        // Создается спецификация, на основе которой будет сформирован запрос с фильтрацией:
        val spec =
            Specification.where(LoanDealSpecification.creditNumberEquals(filter.creditNumber))
                .and(LoanDealSpecification.nameClientEquals(filter.nameClient))
                .and(LoanDealSpecification.innClientEquals(filter.innClient))
                .and(LoanDealSpecification.approvedAmountEquals(filter.approvedAmount))
                .and(LoanDealSpecification.takenAmountEquals(filter.takenAmount))
                .and(LoanDealSpecification.approvedRateEquals(filter.approvedRate))
                .and(LoanDealSpecification.termTrancheEquals(filter.termTranche))
                .and(LoanDealSpecification.createDateGreaterThen(filter.createDateFrom))
                .and(LoanDealSpecification.createDateLessThen(filter.createDateTo))
                .and(LoanDealSpecification.remainingAmountEquals(filter.remainingAmount))
                .and(LoanDealSpecification.statusEquals(filter.status))
                .and(LoanDealSpecification.agreementEquals(filter.agreement))
                .and(LoanDealSpecification.agreementStatusEquals(filter.agreementStatus))

        // Если сортировка происходит по полям связанной сущности, нужно это учесть:
        val sortProperties =
            when {
                filter.sortBy in listOf("innClient", "nameClient") -> "dealRequest.${filter.sortBy}"
                else -> filter.sortBy
            }
        // Создаются параметры сортировки (возрастание/убывание и поле для сортировки):
        val sort = Sort.by(Sort.Direction.fromString(filter.sortDirection), sortProperties)

        // Создается объект пагинации (номер страницы, количество записей на одной странице,
        // параметры сортировки):
        val pageable = PageRequest.of(filter.page - 1, filter.pageSize, sort)

        // Спецификация и пагинация передаются в качестве параметров в метод репозитория:
        val loanDeals: Page<LoanDeal> = loanDealRepository.findAll(spec, pageable)

        // Страница, содержащая массив данных и параметры пагинации преобразуется в DTO:
        val getLoanDealsResponseDto = loanDealDtoMapper.toGetLoanDealsResponseDto(loanDeals)

        // Нумерацию страниц преобразуется из 0-based в 1-based:
        getLoanDealsResponseDto.page += 1

        // Если сделок не найдено, добавляется сообщение:
        with(getLoanDealsResponseDto) {
            if (totalItems == 0) message = "Нет кредитных сделок по заданным критериям"
        }
        return getLoanDealsResponseDto
    }

    @Transactional(readOnly = true)
    override fun getInfoLoanDealClient(dealId: String): GetInfoLoanDealResponseDto {
        if (!RegexUuidUtil.UUID_PATTERN.matches(dealId)) {
            throw InvalidUuidException("Некорректный запрос. Проверьте параметры")
        }
        val findById =
            loanDealRepository
                .findWithCurAccAndDealRequestByDealId(UUID.fromString(dealId))
                .orElseThrow({ LoanDealNotFoundException("Заявка не найдена.") })
        return loanDealDtoMapper.toLoanDealInfoClientResponseDto(findById)
    }

    @Transactional(readOnly = true)
    override fun checkDealsExistence(currAccId: UUID): CheckDealsExistenceResponseDto {
        return CheckDealsExistenceResponseDto(loanDealRepository.hasActiveDeals(currAccId))
    }

    override fun getUploadedDealDocument(
        dealId: UUID,
        documentId: UUID
    ): GetUploadedDealDocumentResponceDto {
        val documentTemplate =
            documentTemplatesRepository
                .getDocumentTemplateById(documentId)
                .orElseThrow({ EntityNotFoundException("Шаблон документа не найден") })
        val responceDto =
            documentTemplateDtoMapper.toGetUploadedDealDocumentResponceDto(documentTemplate)
        responceDto.dealId(dealId)
        responceDto.message("Документ успешно найден")
        return responceDto
    }

    override fun getLoanDealInfo(dealId: UUID): GetLoanDealInfoResponseDto {
        val loanDeal: LoanDeal = loanDealRepository.findById(dealId)
            .orElseThrow { LoanDealNotFoundException(messageSource.getMessage(
                MessageKeys.LOAN_DEAL_NOT_FOUND,
                arrayOf(dealId),
                Locale.getDefault()))
            }

        val documentTemplates: List<String> =
            documentTemplatesRepository.findAll().map { it.content }

        return GetLoanDealInfoResponseDto()
            .content(documentTemplates)
            .createDate(loanDeal.createDate)
            .creditNumber(loanDeal.creditNumber)
            .termTranche(loanDeal.termTranche.toInt())
            .limitId(loanDeal.dealLimit?.limitId)
            .curAccountId(loanDeal.curAccountId)
            .managerId(loanDeal.managerId)
            .subRequestId(loanDeal.dealRequest?.subRequestId)
            .curAccId(loanDeal.curAcc?.curAccId)
    }
}
