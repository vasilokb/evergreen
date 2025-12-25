package aston.lab.loanrequest.demo.service

import aston.lab.loanrequest.demo.data.constant.FormOwnership
import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.demo.data.model.SubRequest
import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.exception.RequestNotFoundException
import aston.lab.loanrequest.demo.data.repository.LoanStatusRepository
import aston.lab.loanrequest.demo.data.repository.SubRequestRepository
import aston.lab.loanrequest.demo.integration.limit.dto.request.LimitRequestLoanRequestIds
import aston.lab.loanrequest.demo.integration.limit.dto.response.LimitInfoResponseDto
import aston.lab.loanrequest.demo.integration.limit.service.LimitService
import aston.lab.loanrequest.demo.exception.LoanRequestStatusChangeException
import aston.lab.loanrequest.demo.integration.orchestrator.service.OrchestratorService
import aston.lab.loanrequest.demo.service.impl.LoanRequestServiceImpl
import aston.lab.loanrequest.demo.service.mapper.LoanRequestDtoMapper
import aston.lab.loanrequest.demo.service.mapper.LoanRequestLimitResponseDtoMapper
import aston.lab.loanrequest.demo.service.mapper.UpdatedDataDtoMapper
import aston.lab.loanrequest.demo.util.DictionaryUtil
import aston.lab.loanrequest.demo.util.MapperUtil
import aston.lab.loanrequest.dto.EditRequestDto
import aston.lab.loanrequest.demo.util.TestFixtures
import aston.lab.loanrequest.dto.ChangeStatusItemDto
import aston.lab.loanrequest.dto.ChangeStatusesRequestDto
import aston.lab.loanrequest.dto.ChangeStatusRequestDto
import aston.lab.loanrequest.dto.LoanRequestDto
import aston.lab.loanrequest.dto.LoanRequestInfoResponseDto
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto
import aston.lab.loanrequest.dto.SubRequestItemResponseDto
import aston.lab.loanrequest.dto.SubRequestsResponseDto
import aston.lab.loanrequest.dto.LoanRequestUnderReviewResponseDto
import com.github.dockerjava.api.exception.InternalServerErrorException
import aston.lab.loanrequest.dto.UpdatedLoanRequestResponseDto
import jakarta.persistence.EntityNotFoundException
import org.junit.jupiter.api.BeforeEach
import org.junit.Assert.assertNotNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.ArgumentCaptor
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.springframework.context.MessageSource
import java.math.BigDecimal
import java.time.Clock
import java.time.OffsetDateTime
import kotlin.test.assertEquals
import java.util.UUID
import java.util.Optional
import kotlin.collections.listOf
import java.time.ZoneOffset
import java.time.Instant

@ExtendWith(MockitoExtension::class)
class LoanRequestServiceImplTest {

    @Mock
    private lateinit var loanPurposeService: LoanPurposeService

    @Mock
    private lateinit var loanPledgeService: LoanPledgeService

    @Mock
    private lateinit var loanStatusService: LoanStatusService

    @Mock
    private lateinit var loanRequestRepository: LoanRequestRepository

    @Mock
    private lateinit var loanRequestDtoMapper: LoanRequestDtoMapper

    @Mock
    private lateinit var loanStatusRepository: LoanStatusRepository

    @Mock
    private lateinit var loanRequestLimitResponseDtoMapper: LoanRequestLimitResponseDtoMapper

    @Mock
    private lateinit var limitService: LimitService

    @Mock
    private lateinit var orchestratorService: OrchestratorService

    @Mock
    private lateinit var updatedDataDtoMapper: UpdatedDataDtoMapper

    @Mock
    private lateinit var messageSource: MessageSource

    @Mock
    private lateinit var clock: Clock

    @Mock
    private lateinit var subRequestRepository: SubRequestRepository

    @InjectMocks
    private lateinit var loanRequestService: LoanRequestServiceImpl

    @Mock
    private lateinit var loanDocumentService: LoanDocumentService

    private val REQUEST_ID = UUID.randomUUID()

    @Nested
    inner class CreateLoanRequest {

        private var loanRequest = LoanRequest(
            requestId = UUID.randomUUID(),
            mainRequestId = MapperUtil.generateMainRequestId(),
            createDate = OffsetDateTime.now(),
            amount = BigDecimal(100000),
            termMonths = 12,
            purpose = DictionaryUtil.purposeEntities[0],
            managerId = UUID.randomUUID(),
            pledge = DictionaryUtil.pledgeEntities[0],
            clientId = UUID.randomUUID(),
            nameClient = "Ivan",
            formOwnership = FormOwnership.OOO,
            innClient = "1234567890",
            ogrnClient = "1234567890123",
            okvedClient = "62.01"
        )

        private val loanRequestDto = LoanRequestDto(
            amount = 100000,
            termMonths = 12,
            purpose = DictionaryUtil.expectedPurposes[0].name,
            managerId = UUID.randomUUID(),
            pledge = DictionaryUtil.pledgeEntities[0].name,
            clientId = UUID.randomUUID(),
            nameClient = "Ivan",
            formOwnership = FormOwnership.OOO.description,
            innClient = "1234567890",
            ogrnClient = "1234567890123",
            okvedClient = "62.01"
        )

        @Test
        @DisplayName("Успешное создание заявки")
        fun createLoanRequest_success() {

            `when`(loanPurposeService.getPurposeByName(any())).thenReturn(DictionaryUtil.purposeEntities[0])
            `when`(loanPledgeService.getPledgeByName(any())).thenReturn(DictionaryUtil.pledgeEntities[0])
            `when`(
                loanRequestDtoMapper.toEntity(
                    loanRequestDto,
                    DictionaryUtil.pledgeEntities[0],
                    DictionaryUtil.purposeEntities[0]
                )
            ).thenReturn(loanRequest)
            val result = loanRequestService.createLoanRequest(loanRequestDto)
            verify(loanRequestRepository).save(loanRequest)
            assertEquals("Заявка успешно создана", result.message)
        }

        @Test
        @DisplayName("Невалидная цель (нет в словаре)")
        fun createLoanRequest_InvalidPurpose() {
            `when`(loanPurposeService.getPurposeByName(any())).thenThrow(IllegalArgumentException::class.java)
            assertThrows<IllegalArgumentException> { loanRequestService.createLoanRequest(loanRequestDto) }
            verify(loanRequestDtoMapper, never()).toEntity(any(), any(), any())
            verify(loanRequestRepository, never()).save(any())
        }

        @Test
        @DisplayName("Невалидный залог (нет в словаре)")
        fun createLoanRequest_InvalidPledge() {
            `when`(loanPledgeService.getPledgeByName(any())).thenThrow(IllegalArgumentException::class.java)
            assertThrows<IllegalArgumentException> { loanRequestService.createLoanRequest(loanRequestDto) }
            verify(loanRequestDtoMapper, never()).toEntity(any(), any(), any())
            verify(loanRequestRepository, never()).save(any())
        }
    }

    @Nested
    @DisplayName("Тесты сервиса для EP 4.2.1.1 Изменение статусов по заявкам сотрудником Банка")
    inner class ChangeRequestsStatus {
        private val successMessage = "Статус заявки успешно изменен"
        private val status = DictionaryUtil.statusEntities[1]
        private val statuses = listOf(LoanStatus(status.id, status.name, status.description))
        private val requestId = UUID.randomUUID();
        private lateinit var loanRequest: LoanRequest

        private val loanRequestDto = ChangeStatusRequestDto(listOf(
            ChangeStatusItemDto(requestId, status.id)
        ))

        @BeforeEach
        fun setup() {
            loanRequest = LoanRequest(
                requestId = requestId,
                mainRequestId = MapperUtil.generateMainRequestId(),
                createDate = OffsetDateTime.parse("2021-06-01T00:00:00Z"),
                amount = BigDecimal(100000),
                termMonths = 12,
                purpose = DictionaryUtil.purposeEntities[0],
                managerId = UUID.randomUUID(),
                closeDate = null,
                status = DictionaryUtil.statusEntities[0],
                pledge = DictionaryUtil.pledgeEntities[0],
                clientId = UUID.randomUUID(),
                nameClient = "Ivan",
                formOwnership = FormOwnership.OOO,
                innClient = "1234567890",
                ogrnClient = "1234567890123",
                okvedClient = "62.01"
            )
        }

        @Test
        @DisplayName("Успешное изменения статуса заявки")
        fun changeRequestsStatus_Ok() {
            whenever(loanStatusRepository.findByIdIn(any())).thenReturn(statuses)
            whenever(loanRequestRepository.findByRequestIdIn(any())).thenReturn(listOf(loanRequest))

            val messageResponseDto = loanRequestService.changeRequestsStatus(loanRequestDto)

            assertEquals(status.name, loanRequest.status?.name)
            assertEquals(successMessage, messageResponseDto.message)

            verify(loanRequestRepository).findByRequestIdIn(any())
            verify(loanStatusRepository).findByIdIn(any())
        }

        @Test
        @DisplayName("Успешное изменения статусов нескольких заявок")
        fun changeRequestsStatus_isOk() {
            val anotherStatus = DictionaryUtil.statusEntities[2]
            val anotherRequestId = UUID.randomUUID()
            val successMessage = "Статусы заявок успешно изменены"

            val anotherLoanRequest = loanRequest.copy(
                requestId = anotherRequestId
            )

            val statuses = listOf(
                LoanStatus(status.id, status.name, status.description),
                LoanStatus(anotherStatus.id, anotherStatus.name, anotherStatus.description)
            )

            val loanRequestDto = ChangeStatusRequestDto(listOf(
                ChangeStatusItemDto(requestId, status.id),
                ChangeStatusItemDto(anotherRequestId, anotherStatus.id)
            ))

            whenever(loanStatusRepository.findByIdIn(any())).thenReturn(statuses)
            whenever(loanRequestRepository.findByRequestIdIn(any())).thenReturn(listOf(loanRequest, anotherLoanRequest))

            val messageResponseDto = loanRequestService.changeRequestsStatus(loanRequestDto)

            assertEquals(status.name, loanRequest.status?.name)
            assertEquals(anotherStatus.name, anotherLoanRequest.status?.name)
            assertEquals(successMessage, messageResponseDto.message)

            verify(loanRequestRepository).findByRequestIdIn(any())
            verify(loanStatusRepository).findByIdIn(any())
        }

        @ParameterizedTest(name = "Успешное изменение статуса на REJECTED_BY...")
        @ValueSource(strings = ["REJECTED_BY_BANK_INITIATIVE", "REJECTED_BY_CLIENT_INITIATIVE"])
        fun changeRequestsStatus_whenChange_thanChangeSuccessfullyAndChangeCloseDate(statusName: String) {
            val fixedInstant = Instant.parse("2025-10-06T12:00:00Z")
            val fixedZone = ZoneOffset.UTC

            whenever(clock.instant()).thenReturn(fixedInstant)
            whenever(clock.zone).thenReturn(fixedZone)

            val expectedDate = OffsetDateTime.ofInstant(fixedInstant, fixedZone)
            val status = LoanStatus(3, statusName, "")
            val loanRequestDto = ChangeStatusRequestDto(listOf(
                ChangeStatusItemDto(requestId, status.id)
            ))

            whenever(loanStatusRepository.findByIdIn(any())).thenReturn(listOf(status))
            whenever(loanRequestRepository.findByRequestIdIn(any())).thenReturn(listOf(loanRequest))

            val messageResponseDto = loanRequestService.changeRequestsStatus(loanRequestDto)

            assertEquals(statusName, loanRequest.status?.name)
            assertEquals(expectedDate, loanRequest.closeDate)
            assertEquals(successMessage, messageResponseDto.message)

            verify(loanRequestRepository).findByRequestIdIn(any())
            verify(loanStatusRepository).findByIdIn(any())
        }

        @Test
        @DisplayName("Исключение EntityNotFoundException если одна или несколько заявок не найдены")
        fun changeRequestsStatus_NotFound() {
            whenever(loanRequestRepository.findByRequestIdIn(any())).thenReturn(listOf())

            assertThrows<EntityNotFoundException> { loanRequestService.changeRequestsStatus(loanRequestDto) }

            verify(loanRequestRepository).findByRequestIdIn(any())
            verify(loanStatusRepository, never()).findByIdIn(any())
        }
    }

    @Nested
    @DisplayName("UT для EP 4.8 Получение информации о заявке на кредит ЮЛ")
    inner class GetLoanRequest {

        private val loanRequest = TestFixtures.loanRequest()
        private val requestId = loanRequest.requestId!!
        private val expectedLoanResponseDto = LoanRequestInfoResponseDto(
            requestId,
            100000,
            12,
            "Пополнение оборотных средств",
            "Поручительство учредителей",
            "Ivan",
            "Общество с ограниченной ответственностью",
            "1234567890",
            "1234567890123",
            "62.01",
            false,
            LoanRequestInfoResponseDto.Status.DRAFT,
            123456789L,
            null
        )

        @Test
        @DisplayName("Успешное получение информации о заявке на кредит ЮЛ")
        fun getLoanRequest_success() {
            whenever(loanRequestRepository.findByRequestId(requestId))
                .thenReturn(loanRequest)
            whenever(loanRequestDtoMapper.toLoanRequestInfoResponseDto(loanRequest, false))
                .thenReturn(expectedLoanResponseDto)

            val actualLoanResponseDto = loanRequestService.getLoanRequest(requestId)

            assertEquals(expectedLoanResponseDto, actualLoanResponseDto)
            verify(loanRequestRepository, times(1)).findByRequestId(requestId)
            verify(loanRequestDtoMapper, times(1)).toLoanRequestInfoResponseDto(loanRequest,false)
        }

        @Test
        @DisplayName("Получение EntityNotFoundException при несуществующем входном requestId")
        fun getLoanRequest_noSuchElementException() {
            whenever(loanRequestRepository.findByRequestId(any()))
                .thenReturn(null)
            whenever(messageSource.getMessage(eq("loanRequest.not.found"), any(), any()))
                .thenReturn("Заявка с requestId $requestId не найдена")

            val exception = assertThrows<EntityNotFoundException> {
                loanRequestService.getLoanRequest(requestId)
            }

            assertEquals("Заявка с requestId $requestId не найдена", exception.message)
            verify(loanRequestRepository, times(1)).findByRequestId(requestId)
            verify(loanRequestDtoMapper, times(0)).toLoanRequestInfoResponseDto(any(),any())
        }

    }

    @Nested
    @DisplayName("EP 4.10, Тесты для метода changeRequestStatusToDeleted")
    inner class ChangeRequestStatusToDeleted {

        private fun createLoanRequest(status: LoanStatus): LoanRequest {
            return LoanRequest(
                requestId = REQUEST_ID,
                amount = BigDecimal(1000),
                clientId = UUID.randomUUID(),
                formOwnership = FormOwnership.OOO,
                innClient = "1234567890",
                mainRequestId = 1000000000000L,
                managerId = UUID.randomUUID(),
                nameClient = "Иванов Иван",
                ogrnClient = "1234567890123",
                purpose = DictionaryUtil.purposeEntities[0],
                pledge = DictionaryUtil.pledgeEntities[0],
                okvedClient = "62.01",
                termMonths = 12,
                status = status
            )
        }

        private val draftStatus = DictionaryUtil.statusEntities.first { it.name == "DRAFT" }
        private val approvedStatus = DictionaryUtil.statusEntities.first { it.name == "APPROVED" }
        private val deletedStatus = DictionaryUtil.statusEntities.first { it.name == "DELETED" }

        private val loanRequestDraft = createLoanRequest(draftStatus)
        private val loanRequestApproved = createLoanRequest(approvedStatus)

        @Test
        @DisplayName("Успешное удаление статуса 'Draft'")
        fun changeStatusToDeleted_whenRequestIsDraft_changesStatusAndSaves() {
            whenever(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(loanRequestDraft))
            whenever(loanStatusService.getStatusByName(Status.DRAFT.toString())).thenReturn(draftStatus)
            whenever(loanStatusService.getStatusByName(Status.DELETED.toString())).thenReturn(deletedStatus)
            whenever(loanRequestRepository.save(loanRequestDraft)).thenReturn(loanRequestDraft)

            val response = loanRequestService.changeRequestStatusToDeleted(REQUEST_ID)
            assertEquals("Статус заявки успешно изменен", response.message)
            argumentCaptor<LoanRequest>().apply {
                verify(loanRequestRepository).save(capture())
                assertEquals(Status.DELETED.toString(), firstValue.status?.name)
            }
        }

        @Test
        @DisplayName("Заявка не найдена")
        fun changeStatusToDeleted_whenRequestNotFound_throwsRequestNotFoundException() {
            whenever(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.empty())
            whenever(messageSource.getMessage(eq("loanRequest.not.found"), any(), any()))
                .thenReturn("Заявка не найдена")

            val exception = assertThrows<RequestNotFoundException> {
                loanRequestService.changeRequestStatusToDeleted(REQUEST_ID)
            }

            assertEquals("Заявка не найдена", exception.message)
            verify(loanRequestRepository, never()).save(any())
        }

        @Test
        @DisplayName("Заявка с другим статусом (не DRAFT) - выбрасывает исключение")
        fun changeStatusToDeleted_whenRequestNotInDraft_throwsLoanRequestStatusChangeException() {
            whenever(loanRequestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(loanRequestApproved))
            whenever(loanStatusService.getStatusByName(Status.DRAFT.toString())).thenReturn(draftStatus)

            val exception = assertThrows<LoanRequestStatusChangeException> {
                loanRequestService.changeRequestStatusToDeleted(REQUEST_ID)
            }

            assertEquals("Некорректный запрос, заявка не находится в статусе 'Черновик'", exception.message)
            verify(loanRequestRepository, never()).save(any())
        }

    }

    @Nested
    @DisplayName("Тесты для EP 4.3 Мониторинг состояния заявок")
    inner class GetLoanRequestsInfoByClientId {

        val loanRequest = TestFixtures.loanRequest()
        val REQUEST_ID = loanRequest.requestId!!
        val CLIENT_ID = loanRequest.clientId
        val STATUS_ID = loanRequest.status?.id!!

        val limitInfoResponseDto = LimitInfoResponseDto(
            UUID.randomUUID(),
            loanRequest.requestId!!,
            BigDecimal.valueOf(300000),
            150000,
            24
        )

        var loanRequestLimitResponseDto = LoanRequestLimitResponseDto(
            loanRequest.mainRequestId,
            loanRequest.requestId!!,
            loanRequest.nameClient,
            loanRequest.innClient,
            loanRequest.amount,
            loanRequest.termMonths.toInt(),
            loanRequest.purpose.id,
            loanRequest.createDate.toLocalDate(),
            loanRequest.status?.id!!,
            loanRequest.closeDate?.toLocalDate(),
            limitInfoResponseDto.approvedAmount,
            limitInfoResponseDto.approvedTermMonths
        )

        val loanRequestIds = LimitRequestLoanRequestIds(listOf(REQUEST_ID))

        @Test
        fun `when statusId is null then findByClientId is called`() {
            whenever(loanRequestRepository.findByClientId(CLIENT_ID))
                .thenReturn(listOf(loanRequest))

            whenever(limitService.getLimitInfoByLoanRequestIds(any()))
                .thenReturn(listOf(limitInfoResponseDto))

            whenever(loanRequestLimitResponseDtoMapper.toDto(loanRequest, limitInfoResponseDto))
                .thenReturn(loanRequestLimitResponseDto)

            val result = loanRequestService.getLoanRequestsInfoByClientId(CLIENT_ID, null)

            assertEquals(1, result.size)
            verify(loanRequestRepository, times(1)).findByClientId(CLIENT_ID)
            verify(limitService, times(1)).getLimitInfoByLoanRequestIds(loanRequestIds)
            verify(loanRequestLimitResponseDtoMapper, times(1))
                .toDto(loanRequest, limitInfoResponseDto)
        }

        @Test
        fun `when statusId is not null then findByClientIdAndStatusId is called`() {
            whenever(loanRequestRepository.findByClientIdAndStatusId(CLIENT_ID, STATUS_ID))
                .thenReturn(listOf(loanRequest))

            whenever(limitService.getLimitInfoByLoanRequestIds(any()))
                .thenReturn(listOf(limitInfoResponseDto))

            whenever(loanRequestLimitResponseDtoMapper.toDto(loanRequest, limitInfoResponseDto))
                .thenReturn(loanRequestLimitResponseDto)

            val result = loanRequestService.getLoanRequestsInfoByClientId(CLIENT_ID, STATUS_ID)

            assertEquals(1, result.size)
            verify(loanRequestRepository, times(1))
                .findByClientIdAndStatusId(CLIENT_ID, STATUS_ID)
            verify(limitService, times(1)).getLimitInfoByLoanRequestIds(loanRequestIds)
            verify(loanRequestLimitResponseDtoMapper, times(1))
                .toDto(loanRequest, limitInfoResponseDto)
        }

        @Test
        fun `when limitService has no matching limit then mapper gets null`() {
            val updatedDto = loanRequestLimitResponseDto.copy(
                approvedAmount = null,
                approvedTermMonths = null
            )

            whenever(loanRequestRepository.findByClientId(CLIENT_ID))
                .thenReturn(listOf(loanRequest))

            whenever(limitService.getLimitInfoByLoanRequestIds(any()))
                .thenReturn(emptyList())

            whenever(loanRequestLimitResponseDtoMapper.toDto(loanRequest, null))
                .thenReturn(updatedDto)

            val result = loanRequestService.getLoanRequestsInfoByClientId(CLIENT_ID, null)

            assertEquals(1, result.size)
            verify(loanRequestRepository, times(1)).findByClientId(CLIENT_ID)
            verify(limitService, times(1)).getLimitInfoByLoanRequestIds(any())
            verify(loanRequestLimitResponseDtoMapper, times(1))
                .toDto(loanRequest, null)
        }

        @Test
        fun `when loanRequests is empty then EntityNotFoundException is thrown`() {
            whenever(loanRequestRepository.findByClientId(CLIENT_ID)).thenReturn(emptyList())

            assertThrows<EntityNotFoundException> {
                loanRequestService.getLoanRequestsInfoByClientId(CLIENT_ID, null)
            }

            verify(loanRequestRepository, times(1)).findByClientId(CLIENT_ID)
            verifyNoInteractions(limitService)
            verifyNoInteractions(loanRequestLimitResponseDtoMapper)
        }

        @Test
        fun `when statusId is not null and limitService throws then InternalServerError is thrown`() {
            whenever(loanRequestRepository.findByClientIdAndStatusId(CLIENT_ID, STATUS_ID))
                .thenReturn(listOf(loanRequest))

            whenever(limitService.getLimitInfoByLoanRequestIds(any()))
                .thenThrow(InternalServerErrorException("Internal Server Error"))

            assertThrows<InternalServerErrorException> {
                loanRequestService.getLoanRequestsInfoByClientId(CLIENT_ID, STATUS_ID)
            }

            verify(loanRequestRepository, times(1))
                .findByClientIdAndStatusId(CLIENT_ID, STATUS_ID)
            verify(limitService, times(1)).getLimitInfoByLoanRequestIds(loanRequestIds)
            verifyNoInteractions(loanRequestLimitResponseDtoMapper)
        }

    }

    @Nested
    @DisplayName("Тесты для метода changeLoanRequestStatuses")
    inner class ChangeLoanRequestStatuses {
        private val validId = UUID.randomUUID()

        private var loanRequest = LoanRequest(
            requestId = validId,
            mainRequestId = MapperUtil.generateMainRequestId(),
            amount = BigDecimal(100000),
            termMonths = 12,
            purpose = DictionaryUtil.purposeEntities[0],
            managerId = UUID.randomUUID(),
            pledge = DictionaryUtil.pledgeEntities[0],
            clientId = UUID.randomUUID(),
            nameClient = "Ivan",
            status = DictionaryUtil.statusEntities[0],
            formOwnership = FormOwnership.OOO,
            innClient = "1234567890",
            ogrnClient = "1234567890123",
            okvedClient = "62.01"
        )

        private var validRequestDto: ChangeStatusesRequestDto = ChangeStatusesRequestDto(
            loanRequestId = listOf(validId),
            statusId = 4
        )

        private var validLoanStatus: LoanStatus = DictionaryUtil.statusEntities[3]

        @Test
        @DisplayName("Успешное изменение статуса заявок")
        fun testChangeLoanRequestStatuses_Success() {
            `when`(loanRequestRepository.findAllById(validRequestDto.loanRequestId))
                .thenReturn(listOf(loanRequest))

            `when`(loanStatusRepository.findById(validRequestDto.statusId))
                .thenReturn(Optional.of(validLoanStatus))

            loanRequestService.changeLoanRequestStatuses(validRequestDto)

            verify(loanRequestRepository, times(1)).saveAll(listOf(loanRequest))
        }

        @Test
        @DisplayName("Проверка исключения, если одна или несколько заявок не найдены")
        fun testChangeLoanRequestStatuses_NotFound() {
            `when`(loanRequestRepository.findAllById(validRequestDto.loanRequestId))
                .thenReturn(emptyList())

            assertThrows<EntityNotFoundException> {
                loanRequestService.changeLoanRequestStatuses(validRequestDto)
            }

            verify(loanRequestRepository, never()).saveAll(listOf(any()))
        }

    }

    @Nested
    @DisplayName("Тесты для метода getSubRequests")
    inner class GetSubRequests {

        private val requestId = UUID.randomUUID()
        private val createDate1 = OffsetDateTime.now().minusDays(1)
        private val createDate2 = OffsetDateTime.now().minusHours(6)
        private val closeDate2 = OffsetDateTime.now()

        private val subRequest1 = mock(SubRequest::class.java)
        private val subRequest2 = mock(SubRequest::class.java)
        private val subRequests = listOf(subRequest1, subRequest2)

        private val subRequestItemDto1 = SubRequestItemResponseDto(
            subRequestId = "111580011-1",
            nameClient = "ООО 'Технологии'",
            innClient = "1234567890",
            takenAmount = BigDecimal("1000000.00"),
            createDate = createDate1,
            subRequestStatus = "Approved",
            closeDate = null
        )

        private val subRequestItemDto2 = SubRequestItemResponseDto(
            subRequestId = "111580011-2",
            nameClient = "ООО 'Технологии'",
            innClient = "1234567890",
            takenAmount = BigDecimal("2000000.00"),
            createDate = createDate2,
            subRequestStatus = "Closed",
            closeDate = closeDate2
        )

        private val subRequestItemDtos = listOf(subRequestItemDto1, subRequestItemDto2)

        @Test
        @DisplayName("Успешное получение списка дочерних заявок")
        fun getSubRequests_success() {
            whenever(subRequestRepository.findByMainRequestRequestId(requestId))
                .thenReturn(Optional.of(subRequests))
            whenever(loanRequestDtoMapper.toSubRequestItemResponseDto(subRequest1))
                .thenReturn(subRequestItemDto1)
            whenever(loanRequestDtoMapper.toSubRequestItemResponseDto(subRequest2))
                .thenReturn(subRequestItemDto2)

            val result = loanRequestService.getSubRequests(requestId)

            assertNotNull(result)
            assertEquals(requestId.toString(), result.requestId)
            assertEquals(subRequestItemDtos, result.subRequests)
            verify(subRequestRepository, times(1)).findByMainRequestRequestId(requestId)
            verify(loanRequestDtoMapper, times(1)).toSubRequestItemResponseDto(subRequest1)
            verify(loanRequestDtoMapper, times(1)).toSubRequestItemResponseDto(subRequest2)
        }

        @Test
        @DisplayName("Получение EntityNotFoundException при отсутствии дочерних заявок")
        fun getSubRequests_emptyOptional() {
            whenever(subRequestRepository.findByMainRequestRequestId(requestId))
                .thenReturn(Optional.empty())

            val exception = assertThrows<EntityNotFoundException> {
                loanRequestService.getSubRequests(requestId)
            }

            assertEquals(EntityNotFoundException::class.java, exception::class.java)
            verify(subRequestRepository, times(1)).findByMainRequestRequestId(requestId)
            verify(loanRequestDtoMapper, never()).toSubRequestItemResponseDto(any())
        }


        @Test
        @DisplayName("Корректный маппинг нескольких дочерних заявок")
        fun getSubRequests_multipleSubRequests() {
            val multipleSubRequests = List(5) { mock(SubRequest::class.java) }
            val multipleDtos = List(5) { index ->
                SubRequestItemResponseDto(
                    subRequestId = "111580011-${index + 1}",
                    nameClient = "ООО 'Технологии'",
                    innClient = "1234567890",
                    takenAmount = BigDecimal.valueOf((index + 1) * 1000000L),
                    createDate = OffsetDateTime.now().minusDays(index.toLong()),
                    subRequestStatus = if (index % 2 == 0) "Approved" else "Pending",
                    closeDate = if (index % 2 == 0) OffsetDateTime.now().plusDays(index.toLong()) else null
                )
            }

            whenever(subRequestRepository.findByMainRequestRequestId(requestId))
                .thenReturn(Optional.of(multipleSubRequests))
            multipleSubRequests.forEachIndexed { index, subRequest ->
                whenever(loanRequestDtoMapper.toSubRequestItemResponseDto(subRequest))
                    .thenReturn(multipleDtos[index])
            }

            val result = loanRequestService.getSubRequests(requestId)

            assertEquals(requestId.toString(), result.requestId)
            assertEquals(multipleDtos, result.subRequests)
            assertEquals(5, result.subRequests.size)
            verify(subRequestRepository, times(1)).findByMainRequestRequestId(requestId)
            multipleSubRequests.forEach { subRequest ->
                verify(loanRequestDtoMapper, times(1)).toSubRequestItemResponseDto(subRequest)
            }
        }

        @Test
        @DisplayName("Проверка корректного использования requestId при вызове репозитория")
        fun getSubRequests_correctRequestIdUsed() {
            whenever(subRequestRepository.findByMainRequestRequestId(requestId))
                .thenReturn(Optional.of(subRequests))
            whenever(loanRequestDtoMapper.toSubRequestItemResponseDto(subRequest1))
                .thenReturn(subRequestItemDto1)
            whenever(loanRequestDtoMapper.toSubRequestItemResponseDto(subRequest2))
                .thenReturn(subRequestItemDto2)

            loanRequestService.getSubRequests(requestId)

            verify(subRequestRepository, times(1)).findByMainRequestRequestId(requestId)
        }

        @Test
        @DisplayName("Проверка структуры возвращаемого SubRequestsResponseDto")
        fun getSubRequests_responseStructure() {
            whenever(subRequestRepository.findByMainRequestRequestId(requestId))
                .thenReturn(Optional.of(subRequests))
            whenever(loanRequestDtoMapper.toSubRequestItemResponseDto(subRequest1))
                .thenReturn(subRequestItemDto1)
            whenever(loanRequestDtoMapper.toSubRequestItemResponseDto(subRequest2))
                .thenReturn(subRequestItemDto2)

            val result = loanRequestService.getSubRequests(requestId)

            assertNotNull(result)
            assertEquals(SubRequestsResponseDto::class.java, result::class.java)
            assertEquals(requestId.toString(), result.requestId)
            assertEquals(2, result.subRequests.size)
            assertEquals("111580011-1", result.subRequests[0].subRequestId)
            assertEquals("111580011-2", result.subRequests[1].subRequestId)
            assertEquals("Approved", result.subRequests[0].subRequestStatus)
            assertEquals("Closed", result.subRequests[1].subRequestStatus)
            assertEquals(null, result.subRequests[0].closeDate)
            assertEquals(closeDate2, result.subRequests[1].closeDate)
        }

        @Test
        @DisplayName("Проверка работы с дочерними заявками без даты закрытия")
        fun getSubRequests_withoutCloseDate() {
            val subRequestsWithoutCloseDate = listOf(subRequest1)
            val subRequestItemDtoWithoutCloseDate = SubRequestItemResponseDto(
                subRequestId = "111580011-1",
                nameClient = "ООО 'Технологии'",
                innClient = "1234567890",
                takenAmount = BigDecimal("1000000.00"),
                createDate = createDate1,
                subRequestStatus = "Approved",
                closeDate = null
            )

            whenever(subRequestRepository.findByMainRequestRequestId(requestId))
                .thenReturn(Optional.of(subRequestsWithoutCloseDate))
            whenever(loanRequestDtoMapper.toSubRequestItemResponseDto(subRequest1))
                .thenReturn(subRequestItemDtoWithoutCloseDate)

            val result = loanRequestService.getSubRequests(requestId)

            assertEquals(1, result.subRequests.size)
            assertEquals(null, result.subRequests[0].closeDate)
            assertEquals("Approved", result.subRequests[0].subRequestStatus)
        }
    }

    @Nested
    @DisplayName("Тесты для проверки editLoanRequest")
    inner class EditLoanRequest {

        val requestId = UUID.randomUUID()

        val editRequestDto = EditRequestDto(
            amount = BigDecimal("10000000.00"),
            termMonths = 36,
            purposeId = 2,
            pledgeId = 2,
            comment = "Дополнительная информация"
        )

        val existingPurpose =
            LoanPurpose(id = 1, name = "WORKING_CAPITAL", description = "Пополнение оборотных средств")
        val existingPledge =
            LoanPledge(id = 1, name = "GUARANTEE_OF_FOUNDERS", description = "Поручительство учредителей")
        val newPurpose = LoanPurpose(id = 2, name = "REFINANCING", description = "Рефинансирование")
        val newPledge = LoanPledge(id = 2, name = "THIRD_PARTY_GUARANTEE", description = "Поручительство третьих лиц")

        val existingLoanRequest = LoanRequest(
            requestId = requestId,
            mainRequestId = 123L,
            createDate = OffsetDateTime.now(),
            amount = BigDecimal("5000000.00"),
            termMonths = 24,
            purpose = existingPurpose,
            pledge = existingPledge,
            managerId = UUID.randomUUID(),
            closeDate = null,
            status = LoanStatus(id = 1, name = "Draft", description = "Черновик"),
            comment = "Старый комментарий",
            clientId = UUID.randomUUID(),
            nameClient = "Иван Иванов",
            formOwnership = FormOwnership.OOO,
            innClient = "1234567890",
            ogrnClient = "1234567890123",
            okvedClient = "12.34"
        )

        val updatedLoanRequest = existingLoanRequest.copy().apply {
            amount = editRequestDto.amount
            termMonths = editRequestDto.termMonths!!.toShort()
            purpose = newPurpose
            pledge = newPledge
            comment = editRequestDto.comment
        }

        @Test
        @DisplayName("Успешное изменение заявки")
        fun editLoanRequest_success() {
            whenever(loanRequestRepository.findById(requestId))
                .thenReturn(Optional.of(existingLoanRequest))
            whenever(loanPurposeService.getPurposeById(editRequestDto.purposeId))
                .thenReturn(newPurpose)
            whenever(loanPledgeService.getPledgeById(editRequestDto.pledgeId))
                .thenReturn(newPledge)
            whenever(loanRequestRepository.save(any<LoanRequest>()))
                .thenReturn(updatedLoanRequest)

            val expectedUpdatedDataDto = UpdatedLoanRequestResponseDto(
                requestId = requestId,
                amount = editRequestDto.amount,
                termMonths = editRequestDto.termMonths,
                purpose = newPurpose.description,
                pledge = newPledge.description,
                comment = editRequestDto.comment
            )

            whenever(updatedDataDtoMapper.toDto(updatedLoanRequest))
                .thenReturn(expectedUpdatedDataDto)
            val result = loanRequestService.editLoanRequest(requestId, editRequestDto)

            assertEquals("Loan request updated successfully.", result.message)
            assertEquals(expectedUpdatedDataDto, result.updatedData)

            verify(loanRequestRepository).findById(requestId)
            verify(loanPurposeService).getPurposeById(editRequestDto.purposeId)
            verify(loanPledgeService).getPledgeById(editRequestDto.pledgeId)
            verify(loanRequestRepository).save(any<LoanRequest>())
            verify(updatedDataDtoMapper).toDto(updatedLoanRequest)
        }

        @Test
        @DisplayName("Заявка не найдена")
        fun editLoanRequest_shouldThrowException_400() {
            whenever(loanRequestRepository.findById(requestId))
                .thenReturn(Optional.empty())

            val exception = assertThrows<RequestNotFoundException> {
                loanRequestService.editLoanRequest(requestId, editRequestDto)
            }

            assertEquals("Сервер не может найти данные согласно запросу", exception.message)
            verify(loanRequestRepository).findById(requestId)
            verifyNoInteractions(loanPurposeService, loanPledgeService)
            verifyNoMoreInteractions(loanRequestRepository)
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера")
        fun editLoanRequest_shouldThrowServerError_WhenDatabaseFails() {
            whenever(loanRequestRepository.findById(requestId))
                .thenReturn(Optional.of(existingLoanRequest))
            whenever(loanPurposeService.getPurposeById(editRequestDto.purposeId))
                .thenReturn(newPurpose)
            whenever(loanPledgeService.getPledgeById(editRequestDto.pledgeId))
                .thenReturn(newPledge)
            whenever(loanRequestRepository.save(any<LoanRequest>()))
                .thenThrow(RuntimeException("Ошибка сервера. Повторите попытку позже."))

            assertThrows<RuntimeException> {
                loanRequestService.editLoanRequest(requestId, editRequestDto)
            }

            verify(loanRequestRepository).findById(requestId)
            verify(loanPurposeService).getPurposeById(editRequestDto.purposeId)
            verify(loanPledgeService).getPledgeById(editRequestDto.pledgeId)
            verify(loanRequestRepository).save(any<LoanRequest>())
            verifyNoInteractions(updatedDataDtoMapper)
        }

    }

    @Nested
    @DisplayName("Тесты для метода sendRequestOnReview")
    inner class SendRequestOnReviewTests {
        private val draftStatus = LoanStatus(1, Status.DRAFT.name, Status.DRAFT.description)
        private val underReviewStatus = LoanStatus(1, Status.UNDER_REVIEW.name, Status.UNDER_REVIEW.description)
        private val loanRequestApproved = TestFixtures.loanRequest()
        private val loanRequestDraft = loanRequestApproved.copy(status = draftStatus)
        private val testRequestId = loanRequestDraft.requestId!!

        private val savedLoanRequest = loanRequestDraft.copy(status = underReviewStatus)
        private val expectedResponseDto = LoanRequestUnderReviewResponseDto(
            savedLoanRequest.requestId,
            savedLoanRequest.status?.description
        )

        @BeforeEach
        fun setUpSendRequest() {
            `when`(loanStatusService.getStatusByName(Status.DRAFT)).thenReturn(draftStatus)
            `when`(loanStatusService.getStatusByName(Status.UNDER_REVIEW)).thenReturn(underReviewStatus)
        }

        @Test
        @DisplayName("Успешное отправка заявки на рассмотрение (статус DRAFT)")
        fun sendRequestOnReview_Success_WhenStatusIsDraft() {
            `when`(loanRequestRepository.findById(testRequestId)).thenReturn(Optional.of(loanRequestDraft))
            `when`(loanRequestRepository.save(savedLoanRequest)).thenReturn(savedLoanRequest)
            `when`(loanRequestDtoMapper.mapToLoanRequestUnderReviewResponseDto(savedLoanRequest)).thenReturn(
                expectedResponseDto
            )

            val result = loanRequestService.sendRequestOnReview(testRequestId)

            verify(loanStatusService).getStatusByName(Status.DRAFT)
            verify(loanStatusService).getStatusByName(Status.UNDER_REVIEW)

            verify(loanRequestRepository).findById(testRequestId)

            val loanRequestCaptor = ArgumentCaptor.forClass(LoanRequest::class.java)
            verify(loanRequestRepository).save(loanRequestCaptor.capture())
            val capturedLoanRequest = loanRequestCaptor.value
            assertEquals(underReviewStatus, capturedLoanRequest.status)
        }

        @Test
        @DisplayName("Ошибка 400: заявка не найдена")
        fun sendRequestOnReview_NotFoundException_WhenRequestDoesNotExist() {
            assertThrows<RequestNotFoundException> {
                loanRequestService.sendRequestOnReview(testRequestId)
            }

            verify(loanRequestRepository, never()).save(any())
            verify(orchestratorService, never()).startLoanRequestApproval(any())
            verify(loanRequestDtoMapper, never()).mapToLoanRequestUnderReviewResponseDto(any())
        }

        @Test
        @DisplayName("Ошибка 404: статус заявки не DRAFT")
        fun sendRequestOnReview_BadRequest_WhenStatusIsNotDraft() {
            `when`(loanRequestRepository.findById(testRequestId)).thenReturn(Optional.of(loanRequestApproved))

            assertThrows<LoanRequestStatusChangeException> {
                loanRequestService.sendRequestOnReview(testRequestId)
            }

            verify(loanRequestRepository, never()).save(any())
            verify(orchestratorService, never()).startLoanRequestApproval(any())
            verify(loanRequestDtoMapper, never()).mapToLoanRequestUnderReviewResponseDto(any())
        }

    }

}
