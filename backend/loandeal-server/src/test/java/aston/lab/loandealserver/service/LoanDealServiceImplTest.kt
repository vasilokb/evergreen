package aston.lab.loandealserver.service

import aston.lab.loandealserver.common.MessageKeys
import aston.lab.loandealserver.data.constant.AgreementStatus
import aston.lab.loandealserver.data.constant.FormOwnership
import aston.lab.loandealserver.data.constant.Purpose
import aston.lab.loandealserver.data.constant.Status
import aston.lab.loandealserver.data.model.CurAcc
import aston.lab.loandealserver.data.model.DealLimit
import aston.lab.loandealserver.data.model.DealRequest
import aston.lab.loandealserver.data.model.DocumentTemplate
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.data.repository.CurAccRepository
import aston.lab.loandealserver.data.repository.DealLimitRepository
import aston.lab.loandealserver.data.repository.DealRequestRepository
import aston.lab.loandealserver.data.repository.DocumentTemplatesRepository
import aston.lab.loandealserver.data.repository.LoanDealRepository
import aston.lab.loandealserver.dto.GetLoanDealInfoResponseDto
import aston.lab.loandealserver.dto.GetUploadedDealDocumentResponceDto
import aston.lab.loandealserver.dto.LoanDealsFilterAndPageDto
import aston.lab.loandealserver.exception.LoanDealNotFoundException
import aston.lab.loandealserver.integration.kafka.producer.DealApprovalNotificationProducerService
import aston.lab.loandealserver.service.impl.LoanDealServiceImpl
import aston.lab.loandealserver.service.mapper.CurAccDtoMapper
import aston.lab.loandealserver.service.mapper.DealLimitDtoMapper
import aston.lab.loandealserver.service.mapper.DealRequestDtoMapper
import aston.lab.loandealserver.service.mapper.DocumentTemplateDtoMapper
import aston.lab.loandealserver.service.mapper.LoanDealAutofillMapper
import aston.lab.loandealserver.service.mapper.LoanDealDtoMapper
import aston.lab.loandealserver.service.mapper.LoanDealDtoMapperImpl
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.Locale
import java.util.Optional
import java.util.UUID
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.assertj.core.api.Assertions.assertThat
import org.junit.Assert.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Spy
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.context.MessageSource
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable

@ExtendWith(MockitoExtension::class)
class LoanDealServiceImplTest {

    @Mock private lateinit var loanDealRepository: LoanDealRepository
    @Mock private lateinit var dealRequestRepository: DealRequestRepository
    @Mock private lateinit var dealLimitRepository: DealLimitRepository
    @Mock private lateinit var curAccRepository: CurAccRepository
    @Mock private lateinit var documentTemplatesRepository: DocumentTemplatesRepository
    @Spy private var loanDealDtoMapper: LoanDealDtoMapper = LoanDealDtoMapperImpl()
    @Mock private lateinit var dealRequestDtoMapper: DealRequestDtoMapper
    @Mock private lateinit var dealLimitDtoMapper: DealLimitDtoMapper
    @Mock private lateinit var loanDealAutofillMapper: LoanDealAutofillMapper
    @Mock private lateinit var curAccDtoMapper: CurAccDtoMapper
    @Mock private lateinit var documentTemplateDtoMapper: DocumentTemplateDtoMapper
    @Mock private lateinit var kafkaProducerService: DealApprovalNotificationProducerService
    @Mock private lateinit var messageSource: MessageSource

    @InjectMocks private lateinit var loanDealService: LoanDealServiceImpl

    private val dealRequest =
        DealRequest(
            subRequestId = "111580011_1",
            mainRequestId = 1110000010000,
            takenAmount = BigDecimal("10000000.00"),
            purpose = Purpose.WORKING_CAPITAL,
            nameClient = "ООО 'ИТехнологии'",
            innClient = "1234567890",
            formOwnership = FormOwnership.OOO,
            ogrnClient = "1234567890123",
            okvedClient = "62.01",
            loanDeal = null
        )

    private val dealLimit =
        DealLimit(
            limitId = UUID.randomUUID(),
            approvedAmount = BigDecimal("10000000.00"),
            approvedRate = BigDecimal("21"),
            approvedTermMonths = 24,
            remainingAmount = BigDecimal("5000000.00"),
            loanDeals = null
        )

    private val curAcc =
        CurAcc(
            curAccId = "40702810700035964668",
            bankName = "ПАО EverGreen",
            bik = "044525225",
            kpp = "773601001",
            swiftCode = "EVGRRUMS",
            loanDeals = null
        )

    @Nested
    @DisplayName("Тестирование реестра сделок с использованием фильтрации")
    inner class GetLoanDealsWithFilterAndPagination {

        val fullFilter =
            LoanDealsFilterAndPageDto(
                creditNumber = "EVG-0101-0001-001",
                nameClient = "ООО%20ИТекстиль",
                innClient = "3664069315",
                approvedAmount = 3500000.00.toBigDecimal(),
                takenAmount = 1500000.00.toBigDecimal(),
                approvedRate = 13.00.toBigDecimal(),
                termTranche = 12,
                createDateFrom = OffsetDateTime.parse("2024-12-26T12:34:56Z"),
                createDateTo = OffsetDateTime.parse("2024-12-27T12:34:56Z"),
                remainingAmount = 2000000.00.toBigDecimal(),
                status = "ISSUED",
                agreement = true,
                agreementStatus = "AGREED",
                page = 1,
                pageSize = 20,
                sortBy = "createDate",
                sortDirection = "desc"
            )

        val partFilter =
            fullFilter.copy(
                approvedAmount = null,
                takenAmount = null,
                approvedRate = null,
                termTranche = null,
                createDateFrom = null,
                createDateTo = null,
                remainingAmount = null,
                status = null,
                agreementStatus = null,
            )

        private val pageLoanDealsEmpty: Page<LoanDeal> = PageImpl(emptyList<LoanDeal>())
        private val pageLoanDeals: Page<LoanDeal> =
            PageImpl(
                listOf(
                    LoanDeal(
                        dealId = UUID.randomUUID(),
                        dealRequest = null,
                        dealLimit = null,
                        curAcc = null,
                        creditNumber = "creditNumber",
                        createDate = OffsetDateTime.now(),
                        closeDate = OffsetDateTime.now(),
                        termTranche = 1,
                        repayTranche = "repayTranche",
                        status = Status.ERROR,
                        managerId = UUID.randomUUID(),
                        agreement = true,
                        agreementStatus = null,
                        comment = null,
                        curAccountId = UUID.randomUUID()
                    )
                )
            )

        @Test
        @DisplayName("Успешный запрос при всех параметрах")
        fun getLoanDealsWithFilterAndPagination_is_ok_when_params_full() {
            getMocks(pageLoanDeals)

            val getLoanDealsResponseDto =
                loanDealService.getLoanDealsWithFilterAndPagination(fullFilter)
            assertNotNull(getLoanDealsResponseDto.data)
            assertNull(getLoanDealsResponseDto.message)
        }

        @Test
        @DisplayName("Успешный запрос при части параметров")
        fun getLoanDealsWithFilterAndPagination_is_ok_when_params_part() {
            getMocks(pageLoanDeals)

            val getLoanDealsResponseDto =
                loanDealService.getLoanDealsWithFilterAndPagination(partFilter)
            assertNotNull(getLoanDealsResponseDto.data)
            assertEquals(1, getLoanDealsResponseDto.pageSize)
            assertNull(getLoanDealsResponseDto.message)
        }

        @Test
        @DisplayName("Успешный запрос, но без найденных элементов")
        fun getLoanDealsWithFilterAndPagination_is_ok_when_not_found() {
            getMocks(pageLoanDealsEmpty)
            assertEquals(
                loanDealService.getLoanDealsWithFilterAndPagination(partFilter).message,
                "Нет кредитных сделок по заданным критериям"
            )
        }

        private fun getMocks(pageLoanDeals: Page<LoanDeal>) {
            whenever(loanDealRepository.findAll(any(), any<Pageable>())).thenReturn(pageLoanDeals)
        }
    }

    @Test
    fun getUploadedDealDocument() {
        val dealId = UUID.fromString("d153e353-2a32-4763-b930-b27fbc980da5")
        val documentId = UUID.fromString("412e8401-e29b-41d4-a716-347645440005")
        val documentTemplate =
            DocumentTemplate(
                documentId,
                code = "",
                name = "",
                content = "",
                createdAt = OffsetDateTime.now(),
                updatedAt = OffsetDateTime.now()
            )
        val responceDto = GetUploadedDealDocumentResponceDto()
        responceDto.documentId(documentId)

        whenever(documentTemplatesRepository.getDocumentTemplateById(any()))
            .thenReturn(Optional.of(documentTemplate))
        whenever(documentTemplateDtoMapper.toGetUploadedDealDocumentResponceDto(any()))
            .thenReturn(responceDto)

        val dealDocument = loanDealService.getUploadedDealDocument(dealId, documentId)

        assertEquals(dealDocument.message, "Документ успешно найден")
    }

    @Nested
    @DisplayName("EP 6.8.1 Получение данных по сделке")
    inner class GetLoanDealInfo {
        private val dealId = UUID.randomUUID()

        private val loanDeal =
            LoanDeal(
                dealId = dealId,
                dealRequest = dealRequest,
                dealLimit = dealLimit,
                curAcc = curAcc,
                creditNumber = "EVG-0101-0001-001",
                createDate = OffsetDateTime.now(),
                closeDate = OffsetDateTime.now().plusMonths(24),
                termTranche = 24,
                repayTranche = "Аннуитетный платеж'",
                status = Status.UNDER_APPROVAL,
                managerId = UUID.randomUUID(),
                agreement = true,
                agreementStatus = AgreementStatus.APPROVAL_PROCESS,
                comment = "В процессе согласования",
                curAccountId = UUID.randomUUID()
            )

        private val documentTemplatesContent: List<String> =
            listOf(
                "Банк EVERGREEN, именуемый в дальнейшем «Банк»...",
                "Содержимое вторго шаблона...",
                "Содержимое третьего шаблона..."
            )

        val documentTemplates =
            documentTemplatesContent.mapIndexed { index, content ->
                DocumentTemplate(
                    id = UUID.randomUUID(),
                    code = "Code_$index",
                    name = "Template $index",
                    content = content,
                    createdAt = OffsetDateTime.now(),
                    updatedAt = OffsetDateTime.now()
                )
            }

        private val validResponseDto =
            GetLoanDealInfoResponseDto()
                .content(documentTemplatesContent)
                .createDate(loanDeal.createDate)
                .creditNumber(loanDeal.creditNumber)
                .termTranche(loanDeal.termTranche.toInt())
                .limitId(loanDeal.dealLimit?.limitId)
                .curAccountId(loanDeal.curAccountId)
                .managerId(loanDeal.managerId)
                .subRequestId(loanDeal.dealRequest?.subRequestId)
                .curAccId(curAcc.curAccId)

        @Test
        @DisplayName("Успешное получение данных по сделке")
        fun getLoanDealInfo_Success() {
            Mockito.`when`(loanDealRepository.findById(dealId)).thenReturn(Optional.of(loanDeal))

            Mockito.`when`(documentTemplatesRepository.findAll()).thenReturn(documentTemplates)

            val result = loanDealService.getLoanDealInfo(dealId)

            assertThat(result).isNotNull.usingRecursiveComparison().isEqualTo(validResponseDto)

            verify(loanDealRepository).findById(dealId)
            verify(documentTemplatesRepository).findAll()
        }

        @Test
        @DisplayName("Проверка исключения, если данные о сделке не найдены")
        fun getLoanDealInfo_NotFound() {
            Mockito.`when`(loanDealRepository.findById(dealId)).thenReturn(Optional.empty())

            Mockito.`when`(messageSource.getMessage(
                MessageKeys.LOAN_DEAL_NOT_FOUND,
                arrayOf(dealId),
                Locale.getDefault()))
                .thenReturn("Сделка c ${dealId} не найдена")

            assertThrows<LoanDealNotFoundException> { loanDealService.getLoanDealInfo(dealId) }

            verify(loanDealRepository).findById(dealId)
            verify(documentTemplatesRepository, never()).findAll()
        }
    }
}
