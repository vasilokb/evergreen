package aston.lab.loandealserver.IT.service

import aston.lab.loandealserver.IT.AbstractIT
import aston.lab.loandealserver.data.constant.AgreementStatus
import aston.lab.loandealserver.data.constant.FormOwnership
import aston.lab.loandealserver.data.constant.Purpose
import aston.lab.loandealserver.data.constant.Status
import aston.lab.loandealserver.data.model.CurAcc
import aston.lab.loandealserver.data.model.DealLimit
import aston.lab.loandealserver.data.model.DealRequest
import aston.lab.loandealserver.data.model.LoanDeal
import aston.lab.loandealserver.data.repository.CurAccRepository
import aston.lab.loandealserver.data.repository.DealLimitRepository
import aston.lab.loandealserver.data.repository.DealRequestRepository
import aston.lab.loandealserver.data.repository.LoanDealRepository
import aston.lab.loandealserver.dto.AgreementStatusUpdate
import aston.lab.loandealserver.dto.ChangeLoanDealStatusRequestDto
import aston.lab.loandealserver.dto.ChangeLoanDealStatusResponseDto
import aston.lab.loandealserver.dto.CheckDealsExistenceResponseDto
import aston.lab.loandealserver.dto.GetInfoLoanDealResponseDto
import aston.lab.loandealserver.dto.LoanDealAutofillResponseDto
import aston.lab.loandealserver.dto.LoanDealDto
import aston.lab.loandealserver.dto.SendDealForApprovalRequestDto
import aston.lab.loandealserver.dto.SendDealForApprovalResponseDto
import aston.lab.loandealserver.exception.InvalidUuidException
import aston.lab.loandealserver.exception.LoanDealNotFoundException
import aston.lab.loandealserver.exception.LoanDealStatusValidationException
import aston.lab.loandealserver.integration.kafka.producer.DealApprovalNotificationProducerService
import aston.lab.loandealserver.service.LoanDealService
import jakarta.persistence.EntityNotFoundException
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.*
import kotlin.jvm.optionals.getOrNull
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.mockito.kotlin.any
import org.mockito.kotlin.doNothing
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional

class LoanDealServiceImplIT : AbstractIT() {

    @MockitoBean private lateinit var kafkaProducerService: DealApprovalNotificationProducerService

    @Autowired private lateinit var loanDealService: LoanDealService

    @Autowired private lateinit var loanDealRepository: LoanDealRepository

    @Autowired private lateinit var dealRequestRepository: DealRequestRepository

    @Autowired private lateinit var dealLimitRepository: DealLimitRepository

    @Autowired private lateinit var curAccRepository: CurAccRepository

    private val testCurAcc =
        CurAcc("40702810700035964668", "ПАО EverGreen", "044525225", "773601001", "EVGRRUMS")

    private val testDealLimit =
        DealLimit(
            UUID.fromString("19f3ee06-96f1-4c9c-993c-3ca3bf0907d5"),
            BigDecimal.valueOf(10000000.00),
            BigDecimal.valueOf(21.00),
            24,
            BigDecimal.valueOf(5000000.00)
        )

    private val testDealRequest =
        DealRequest(
            "1110000010003",
            111000001000,
            BigDecimal.valueOf(10000000.00),
            Purpose.BUSINESS_EXPANSION,
            "ООО 'ИТехнологии'",
            "1234567890",
            FormOwnership.OOO,
            "1234567890123",
            "62.01"
        )

    private val testLoanDeal =
        LoanDeal(
            UUID.fromString("412e8401-e29b-41d4-a716-347645440001"),
            testDealRequest,
            testDealLimit,
            testCurAcc,
            "EVG-0101-0001-001",
            OffsetDateTime.now(),
            OffsetDateTime.now().plusDays(7),
            12,
            "Аннуитетный платеж",
            Status.UNDER_APPROVAL,
            UUID.fromString("550e8400-e29b-41d4-a716-446655440012"),
            true,
            AgreementStatus.NOT_AGREED,
            "Отказано по причине банкротства клиента",
            UUID.randomUUID()
        )

    private fun createTestLoanDealDto(): LoanDealDto {
        return LoanDealDto().apply {
            limitId = UUID.randomUUID()
            mainRequestId = "40001010110"
            subRequestId = "400010101103"
            takenAmount = 100000.00
            approvedTermMonths = 15
            nameClient = "ООО Ромашка"
            formOwnership = "Индивидуальный предприниматель"
            innClient = "1234567890"
            ogrnClient = "1023456789543"
            okvedClient = "62.01"
            approvedRate = 15.00
            approvedAmount = 10000000.00
            remainingAmount = 5000000.00
            termTranche = 6
            curAccId = "12698563214563254156"
            agreement = true
        }
    }

    private fun getStatus(): AgreementStatusUpdate {
        return AgreementStatusUpdate().apply {
            agreementStatus = AgreementStatusUpdate.AgreementStatusEnum.AGREED
        }
    }

    @Test
    @DisplayName("Базовый интеграционный тест создания сделки с PostgreSQL")
    fun `createLoanRequest should save entities to all repositories`() {

        val loanDealDto = createTestLoanDealDto()

        val response = loanDealService.createLoanRequest(loanDealDto)

        assertNotNull(response.dealId)
        assertEquals("Данные по сделке успешно сохранены", response.message)

        val dealId: UUID = UUID.fromString(response.dealId)
        // Получаем сохраненную запись
        val savedLoanDeal = loanDealRepository.findById(dealId).getOrNull()
        assertNotNull(savedLoanDeal)

        // Проверяем связанные сущности
        assertNotNull(savedLoanDeal!!.dealRequest)
        assertNotNull(savedLoanDeal.dealLimit)
        assertNotNull(savedLoanDeal.curAcc)

        // Проверяем сохранение в репозиториях
        assertTrue(dealRequestRepository.existsById(savedLoanDeal.dealRequest!!.subRequestId))
        assertTrue(dealLimitRepository.existsById(savedLoanDeal.dealLimit!!.limitId))
        assertTrue(curAccRepository.existsById(savedLoanDeal.curAcc!!.curAccId))

        val savedDeal = loanDealRepository.findById(dealId).getOrNull()

        // проверка маппинга DTO в сущности
        assertEquals(loanDealDto.subRequestId, savedDeal?.dealRequest?.subRequestId.toString())
        assertEquals(loanDealDto.mainRequestId, savedDeal?.dealRequest?.mainRequestId.toString())
        assertEquals(
            loanDealDto.takenAmount.toString(),
            savedDeal?.dealRequest?.takenAmount.toString()
        )
        assertEquals(loanDealDto.nameClient, savedDeal?.dealRequest?.nameClient)
        assertEquals(loanDealDto.innClient, savedDeal?.dealRequest?.innClient)
        assertEquals(loanDealDto.ogrnClient, savedDeal?.dealRequest?.ogrnClient)
        assertEquals(loanDealDto.okvedClient, savedDeal?.dealRequest?.okvedClient)

        assertEquals(loanDealDto.limitId, savedDeal?.dealLimit?.limitId)

        assertEquals(loanDealDto.curAccId, savedDeal?.curAcc?.curAccId)
    }

    @Test
    @DisplayName("Повторное создание сделки с теми же идентификаторами должно вызывать ошибку")
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    fun `should throw exception when duplicate ids`() {
        val loanDealDto = createTestLoanDealDto()

        // Первое успешное сохранение
        val firstResponse = loanDealService.createLoanRequest(loanDealDto)
        assertNotNull(firstResponse.dealId)

        assertThrows<DataIntegrityViolationException> {
            loanDealService.createLoanRequest(loanDealDto)
        }
    }

    @Test
    @DisplayName("Базовый успешный тест обновления статуса")
    fun `updateAgreementStatus should update status and return response`() {

        val deal = createTestLoanDealDto()
        val saveDeal = loanDealService.createLoanRequest(deal)
        val status = getStatus()

        val result = loanDealService.updateAgreementStatus(UUID.fromString(saveDeal.dealId), status)

        assertEquals(result.agreementStatus, "AGREED")
        assertEquals(result.message, "Операция успешно завершена")

        val updatedDeal = loanDealRepository.findById(UUID.fromString(saveDeal.dealId)).get()
        assertEquals(updatedDeal.agreementStatus, AgreementStatus.AGREED)
    }

    @Test
    @DisplayName("Тест для случая, когда сделка не найдена")
    fun `updateAgreementStatus should throw when deal not found`() {

        val nonExistentDealId = UUID.randomUUID()
        val status = getStatus()

        assertThrows<EntityNotFoundException> {
                loanDealService.updateAgreementStatus(nonExistentDealId, status)
            }
            .also { assertEquals(it.message, "Сделки с id $nonExistentDealId не существует") }
    }

    @Nested
    @DisplayName("Отправка сделки на согласование")
    inner class SendLoanDealForApproval {

        val requestDto =
            SendDealForApprovalRequestDto()
                .dealId(UUID.fromString("412e8401-e29b-41d4-a716-347645440001"))!!

        val responseDto =
            SendDealForApprovalResponseDto().apply {
                message = "Договор отправлен на согласование"
                dealId = UUID.fromString("412e8401-e29b-41d4-a716-347645440001")
                agreementStatus =
                    SendDealForApprovalResponseDto.AgreementStatusEnum.APPROVAL_PROCESS
            }

        @BeforeEach
        fun setUp() {
            doNothing().`when`(kafkaProducerService).sendNotification(any())
            loanDealRepository.saveAndFlush(testLoanDeal)
        }

        @Test
        @DisplayName("Успешная отправка сделки на согласование")
        fun sendLoanDealForApproval_CompletedSuccessfully() {

            val dto = loanDealService.sendDealForApproval(requestDto)
            assertNotNull(dto)
            assertEquals(dto.dealId, responseDto.dealId)
            assertEquals(dto.agreementStatus, responseDto.agreementStatus)
            assertEquals(dto.message, responseDto.message)
        }

        @Test
        @DisplayName("Сделка с переданным dealId не найдена в БД")
        fun sendLoanDealForApproval_Failed_LoanDealNotFound() {

            val requestDto = SendDealForApprovalRequestDto().dealId(UUID.randomUUID())
            val exception =
                assertThrows<LoanDealNotFoundException> {
                    loanDealService.sendDealForApproval(requestDto)
                }
            assertEquals("Сервер не может найти данные согласно запросу", exception.message)
        }
    }

    @Nested
    @DisplayName("EP 6.3 Изменение статуса договора")
    inner class ChangeLoanDealStatus {

        val requestDto: ChangeLoanDealStatusRequestDto = ChangeLoanDealStatusRequestDto()

        val responseDto =
            ChangeLoanDealStatusResponseDto().apply { message = "Статус договора успешно изменен" }

        private val dealId = UUID.fromString("412e8401-e29b-41d4-a716-347645440001")

        @AfterEach
        fun setStatusToDefault() {
            testLoanDeal.status = Status.UNDER_APPROVAL
        }

        fun setUpLoanDeal(status: Status) {
            testLoanDeal.status = status
            loanDealRepository.saveAndFlush(testLoanDeal)
        }

        @ParameterizedTest
        @CsvSource(
            value =
                [
                    // Из ERROR в UNDER_APPROVAL
                    "ERROR, UNDER_APPROVAL",

                    // Из UNDER_APPROVAL в ISSUED/REJECTED/ERROR
                    "UNDER_APPROVAL, ISSUED",
                    "UNDER_APPROVAL, REJECTED_BY_BANK",
                    "UNDER_APPROVAL, REJECTED_BY_CLIENT",
                    "UNDER_APPROVAL, ERROR",

                    // Из ISSUED в PAYMENT_FAILURE*
                    "ISSUED, PAYMENT_FAILURE_DUE_TO_CLIENT",
                    "ISSUED, PAYMENT_FAILURE_DUE_TO_BANK",

                    // В CLOSED из ISSUED или PAYMENT_FAILURE_DUE_TO_BANK
                    "ISSUED, CLOSED",
                    "PAYMENT_FAILURE_DUE_TO_BANK, CLOSED"
                ]
        )
        @DisplayName("Успешное изменение статуса договора по сценарию (200 ок)")
        fun changeLoanDealStatus_CompletedSuccessfullyFromUnderApproval(
            oldStatus: String,
            newStatus: String
        ) {
            setUpLoanDeal(Status.fromString(oldStatus))
            requestDto.status = ChangeLoanDealStatusRequestDto.StatusEnum.valueOf(newStatus)
            responseDto.status = ChangeLoanDealStatusResponseDto.StatusEnum.valueOf(newStatus)
            val dto = loanDealService.changeLoanDealStatus(dealId, requestDto)
            assertNotNull(dto)
            assertEquals(dto.status, responseDto.status)
            assertEquals(dto.message, responseDto.message)
        }

        @Test
        @DisplayName("Сделка с переданным dealId не найдена в БД")
        fun changeLoanDealStatus_Failed_LoanDealNotFound() {
            requestDto.status = ChangeLoanDealStatusRequestDto.StatusEnum.valueOf("ERROR")
            assertThrows<LoanDealNotFoundException> {
                    loanDealService.changeLoanDealStatus(UUID.randomUUID(), requestDto)
                }
                .also { assertEquals(it.message, "Сервер не может найти данные согласно запросу") }
        }

        @ParameterizedTest
        @CsvSource(
            value =
                [
                    // 1. Нельзя перейти в UNDER_APPROVAL (кроме случая из ERROR)
                    "ISSUED, UNDER_APPROVAL",
                    "REJECTED_BY_BANK, UNDER_APPROVAL",
                    "REJECTED_BY_CLIENT, UNDER_APPROVAL",
                    "PAYMENT_FAILURE_DUE_TO_CLIENT, UNDER_APPROVAL",
                    "PAYMENT_FAILURE_DUE_TO_BANK, UNDER_APPROVAL",
                    "CLOSED, UNDER_APPROVAL",

                    // 2. Нельзя перейти в ISSUED/REJECTED/ERROR не из UNDER_APPROVAL
                    "ISSUED, ISSUED",
                    "REJECTED_BY_BANK, REJECTED_BY_BANK",
                    "REJECTED_BY_CLIENT, REJECTED_BY_CLIENT",
                    "ERROR, ERROR",
                    "PAYMENT_FAILURE_DUE_TO_CLIENT, ISSUED",
                    "CLOSED, REJECTED_BY_BANK",

                    // 3. Нельзя перейти в PAYMENT_FAILURE* не из ISSUED
                    "UNDER_APPROVAL, PAYMENT_FAILURE_DUE_TO_CLIENT",
                    "REJECTED_BY_BANK, PAYMENT_FAILURE_DUE_TO_BANK",
                    "CLOSED, PAYMENT_FAILURE_DUE_TO_CLIENT",

                    // 4. Нельзя перейти в CLOSED не из ISSUED или PAYMENT_FAILURE_DUE_TO_BANK
                    "UNDER_APPROVAL, CLOSED",
                    "REJECTED_BY_CLIENT, CLOSED",
                    "PAYMENT_FAILURE_DUE_TO_CLIENT, CLOSED",
                    "ERROR, CLOSED",

                    // 5. Прочие нелогичные переходы
                    "CLOSED, ISSUED",
                    "REJECTED_BY_CLIENT, PAYMENT_FAILURE_DUE_TO_BANK",
                    "ERROR, REJECTED_BY_CLIENT"
                ]
        )
        @DisplayName(
            "Переданный статус не соответствует сценарию изменения статусов (422 Unprocessable Entity)"
        )
        fun changeLoanDealStatus_FailedInvalidScenario(oldStatus: String, newStatus: String) {
            setUpLoanDeal(Status.fromString(oldStatus))
            requestDto.status = ChangeLoanDealStatusRequestDto.StatusEnum.valueOf(newStatus)
            assertThrows<LoanDealStatusValidationException> {
                    loanDealService.changeLoanDealStatus(dealId, requestDto)
                }
                .also {
                    assertEquals(it.message, "Некорректный запрос. Проверьте корректность статуса")
                }
        }
    }

    @Nested
    @DisplayName("EP 6.2.1 Автозаполнение полей по сделке на кредит")
    inner class GetLoanDealAutofill {

        val dealId = "412e8401-e29b-41d4-a716-347645440001"

        @Test
        @DisplayName("Успешное получение данных для автозаполнения")
        fun getLoanDealAutofill_CompletedSuccessfully() {

            loanDealRepository.saveAndFlush(testLoanDeal)
            val response = loanDealService.getLoanDealAutofill(dealId)

            val expected =
                LoanDealAutofillResponseDto().apply {
                    nameClient = "ООО 'ИТехнологии'"
                    innClient = "1234567890"
                    ogrnClient = "1234567890123"
                    formOwnership = "OOO"
                    okvedClient = "62.01"
                    approvedAmount = BigDecimal("10000000.00")
                    remainingAmount = BigDecimal("5000000.00")
                    takenAmount = BigDecimal("10000000.00")
                    approvedTermMonths = BigDecimal(24)
                    approvedRate = BigDecimal("21.00")
                    termTranche = BigDecimal(12)
                    curAccId = "40702810700035964668"
                    comment = "Отказано по причине банкротства клиента"
                    agreement = true
                }

            assertEquals(expected, response)
        }

        @Test
        @DisplayName("Сделка не найдена")
        fun getLoanDealAutofill_LoanDealNotFound() {

            val exception =
                assertThrows<LoanDealNotFoundException> {
                    loanDealService.getLoanDealAutofill(UUID.randomUUID().toString())
                }
            assertEquals("Сервер не может найти данные согласно запросу", exception.message)
        }

        @Test
        @DisplayName("Автозаполнение сделки без комментария")
        fun getLoanDealAutofill_MissingComment() {

            val loanDealWithoutComment = testLoanDeal.copy(comment = null)
            loanDealRepository.saveAndFlush(loanDealWithoutComment)
            val response = loanDealService.getLoanDealAutofill(dealId)
            assertEquals(null, response.comment)
        }
    }

    @Nested
    @DisplayName(value = "EP 6.11 Получение информации о сделке клиента")
    inner class GetLoanDealInfo {
        @Test
        @DisplayName("Получение данных с корректным статусом")
        fun getLoanDeal_ValidInfo_ReturnValidRequest() {
            val dealId = "412e8401-e29b-41d4-a716-347645440001"
            loanDealRepository.saveAndFlush(testLoanDeal)
            val response = loanDealService.getInfoLoanDealClient(dealId)
            val mockDto =
                GetInfoLoanDealResponseDto().apply {
                    nameClient = "ООО 'ИТехнологии'"
                    creditNumber = "EVG-0101-0001-001"
                    innClient = "1234567890"
                    approvedAmount = BigDecimal("10000000.00")
                    takenAmount = BigDecimal("10000000.00")
                    approvedRate = BigDecimal("21.00")
                    termTranche = 12
                    ogrnClient = "1234567890123"
                    okvedClient = "62.01"
                    approvedTermMonths = 24
                    formOwnership = "OOO"
                    curAccId = "40702810700035964668"
                    comment = "Отказано по причине банкротства клиента"
                }
            assertEquals(mockDto, response)
        }

        @Test
        @DisplayName("Получение данных с не валидным входом данных")
        fun getLoanDeal_InValidInfo_ReturnInValidRequest() {
            val invalidUuid = "invalid-uuid"
            assertThrows<InvalidUuidException> {
                    loanDealService.getInfoLoanDealClient(invalidUuid)
                }
                .apply { assertEquals("Некорректный запрос. Проверьте параметры", message) }
        }

        @Test
        @DisplayName("заявка не найдено при валидных параметрах")
        fun getLoanDeal_ValidInfo_ReturnNotFoundException() {
            val validUuid = "550e8400-e29b-41d4-a716-446655440000"
            assertThrows<LoanDealNotFoundException> {
                    loanDealService.getInfoLoanDealClient(validUuid)
                }
                .apply { assertEquals("Заявка не найдена.", message) }
        }
    }

    @Nested
    @DisplayName("EP 9.3.5 Проверка наличия активных сделок для закрытия расчетного счета")
    inner class CheckDealsExistenceTest {

        @Test
        @DisplayName("Счет найден")
        fun checkDealsExistenceFound() {
            val curAccountId: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440012")
            assertTrue(loanDealService.checkDealsExistence(curAccountId).hasActiveDeal)
        }

        @Test
        @DisplayName("Счет не найден")
        fun checkDealsExistenceNotFound() {
            val curAccountId: UUID = UUID.fromString("d153e353-2a32-4763-b930-b27fbc980da5")
            assertFalse(loanDealService.checkDealsExistence(curAccountId).hasActiveDeal)
        }

        @Test
        @DisplayName("Проверка общей работоспособности метода")
        fun checkDealsExistenceBase() {
            val curAccountId: UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440012")
            val expected = CheckDealsExistenceResponseDto(true)

            assertEquals(expected, loanDealService.checkDealsExistence(curAccountId))
        }
    }
}
