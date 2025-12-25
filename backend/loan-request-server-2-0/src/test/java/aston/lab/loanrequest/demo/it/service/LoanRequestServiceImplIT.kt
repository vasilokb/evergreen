package aston.lab.loanrequest.demo.it.service

import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.demo.data.repository.LoanPledgeRepository
import aston.lab.loanrequest.demo.data.repository.LoanPurposeRepository
import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.data.repository.LoanStatusRepository
import aston.lab.loanrequest.demo.dto.LoanRequestFilterPageDto
import aston.lab.loanrequest.demo.exception.FilteredDataNotFoundException
import aston.lab.loanrequest.demo.exception.LoanRequestStatusChangeException
import aston.lab.loanrequest.demo.exception.RequestNotFoundException
import aston.lab.loanrequest.demo.it.AbstractIntegrationTest
import aston.lab.loanrequest.demo.service.LoanRequestService
import aston.lab.loanrequest.demo.util.TestFixtures
import aston.lab.loanrequest.dto.EditRequestDto
import aston.lab.loanrequest.dto.ChangeStatusesRequestDto
import jakarta.persistence.EntityNotFoundException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import java.math.BigDecimal
import java.util.*
import kotlin.test.Test

class LoanRequestServiceImplIT(
    private var loanRequestService: LoanRequestService,
    private var loanRequestRepository: LoanRequestRepository,
    private var loanStatusRepository: LoanStatusRepository,
    private var loanPledgeRepository: LoanPledgeRepository,
    private var loanPurposeRepository: LoanPurposeRepository,
) : AbstractIntegrationTest() {

    @Nested
    @DisplayName("Тесты сервиса изменения статуса заявки на DELETED")
    inner class ChangeStatusToDeleted {

        @BeforeEach
        fun setUp() {
            loanRequestRepository.deleteAll()
            loanStatusRepository.deleteAll()

            loanStatusRepository.saveAll(
                listOf(
                    LoanStatus(id = 0, name = Status.DRAFT.toString(), description = "Draft"),
                    LoanStatus(id = 0, name = Status.DELETED.toString(), description = "Deleted"),
                    LoanStatus(id = 0, name = Status.APPROVED.toString(), description = "Approved")
                )
            )
        }

        @Test
        @DisplayName("Успешное удаление заявки в статусе DRAFT")
        fun deleteDraftLoanRequest_Success() {
            val request = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.DRAFT.toString())
                    .orElseThrow { IllegalStateException("Статус DRAFT не найден") }
            }
            val saved = loanRequestRepository.save(request)

            val response = loanRequestService.changeRequestStatusToDeleted(saved.requestId!!)

            assertThat(response.message).isEqualTo("Статус заявки успешно изменен")

            val expectedDeletedStatus = loanStatusRepository.findByName(Status.DELETED.toString())
                .orElseThrow { IllegalStateException("") }

            val updated = loanRequestRepository.findById(saved.requestId!!).orElseThrow()
            assertThat(updated.status?.id).isEqualTo(expectedDeletedStatus.id)
        }

        @Test
        @DisplayName("Попытка удалить заявку не в статусе DRAFT")
        fun deleteNonDraftLoanRequest_BadRequest() {
            val request = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.APPROVED.toString())
                    .orElseThrow { IllegalStateException("Статус APPROVED не найден") }
            }
            val saved = loanRequestRepository.save(request)

            assertThatThrownBy {
                loanRequestService.changeRequestStatusToDeleted(saved.requestId!!)
            }
                .isInstanceOf(LoanRequestStatusChangeException::class.java)
        }

        @Test
        @DisplayName("Попытка удалить несуществующую заявку")
        fun deleteNonExistentLoanRequest_NotFound() {
            val nonExistentId = UUID.randomUUID()

            assertThatThrownBy {
                loanRequestService.changeRequestStatusToDeleted(nonExistentId)
            }
                .isInstanceOf(RequestNotFoundException::class.java)
        }

    }

    @Nested
    @DisplayName("Тесты генерации PDF файла заявки")
    inner class CheckPdfContent {

        private lateinit var savedRequestId: UUID

        @BeforeEach
        fun setUp() {
            loanRequestRepository.deleteAll()
            loanStatusRepository.deleteAll()

            loanStatusRepository.saveAll(
                listOf(
                    LoanStatus(id = 0, name = Status.DRAFT.toString(), description = "Draft"),
                    LoanStatus(id = 0, name = Status.DELETED.toString(), description = "Deleted"),
                    LoanStatus(id = 0, name = Status.APPROVED.toString(), description = "Approved")
                )
            )

            val draftStatus = loanStatusRepository.findByName(Status.DRAFT.toString())
                .orElseThrow { IllegalStateException("Статус DRAFT не найден") }

            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = draftStatus
                nameClient = "Ivan"
                innClient = "1234567890"
                okvedClient = "62.01"
                clientId = UUID.randomUUID()
            }

            val savedRequest = loanRequestRepository.save(loanRequest)
            savedRequestId = savedRequest.requestId!!
        }

        @Test
        @DisplayName("Должен вернуть непустой массив байтов при генерации PDF")
        fun `should return non-empty byte array when generating pdf`() {

            val pdfBytes = loanRequestService.downloadPdfFile(savedRequestId)

            assertThat(pdfBytes).isNotNull.isNotEmpty
        }

        @Test
        @DisplayName("Должен сгенерировать валидный PDF файл")
        fun `should generate valid pdf file`() {
            val pdfBytes = loanRequestService.downloadPdfFile(savedRequestId)

            val pdfHeader = String(pdfBytes.copyOfRange(0, 4))
            assertThat(pdfHeader).isEqualTo("%PDF")
        }

        @Test
        @DisplayName("Должен выбросить исключение когда заявка не найдена")
        fun `should throw exception when loan request not found`() {
            val nonExistentId = UUID.randomUUID()

            assertThatThrownBy {
                loanRequestService.downloadPdfFile(nonExistentId)
            }.isInstanceOf(EntityNotFoundException::class.java)
        }
    }

    @Nested
    @DisplayName("Тесты сервиса редактирования заявки на кредит")
    inner class EditLoanRequest {

        private lateinit var draftPurpose: LoanPurpose
        private lateinit var draftPledge: LoanPledge
        private lateinit var draftStatus: LoanStatus

        @BeforeEach
        fun setUp() {
            loanRequestRepository.deleteAll()
            loanPurposeRepository.deleteAll()
            loanPledgeRepository.deleteAll()
            loanStatusRepository.deleteAll()

            draftPurpose = loanPurposeRepository.save(
                LoanPurpose(0, "WORKING_CAPITAL", "Пополнение оборотных средств")
            )
            draftPledge = loanPledgeRepository.save(
                LoanPledge(0, "GUARANTEE_OF_FOUNDERS", "Поручительство учредителей")
            )
            draftStatus = loanStatusRepository.save(
                LoanStatus(0, "DRAFT", "Черновик")
            )
        }

        @Test
        @DisplayName("Успешное редактирование существующей заявки")
        fun editExistingLoanRequest_Success() {
            val originalRequest = TestFixtures.loanRequest().apply {
                requestId = null
                amount = BigDecimal("5000000.00")
                termMonths = 24
                purpose = draftPurpose
                pledge = draftPledge
                status = draftStatus
                comment = "Старый комментарий"
            }
            val savedRequest = loanRequestRepository.save(originalRequest)

            val editDto = EditRequestDto(
                amount = BigDecimal("10000000.00"),
                termMonths = 36,
                purposeId = draftPurpose.id!!,
                pledgeId = draftPledge.id!!,
                comment = "Новый комментарий"
            )

            val response = loanRequestService
                .editLoanRequest(savedRequest.requestId!!, editDto)

            assertThat(response.message).isEqualTo("Loan request updated successfully.")

            val updatedRequest = loanRequestRepository.findById(savedRequest.requestId!!)
                .orElseThrow { IllegalStateException("Заявка не найдена после обновления") }

            assertThat(updatedRequest.amount).isEqualByComparingTo(BigDecimal("10000000.00"))
            assertThat(updatedRequest.termMonths).isEqualTo(36.toShort())
            assertThat(updatedRequest.comment).isEqualTo("Новый комментарий")
            assertThat(updatedRequest.purpose?.id).isEqualTo(draftPurpose.id)
            assertThat(updatedRequest.pledge?.id).isEqualTo(draftPledge.id)
        }

        @Test
        @DisplayName("Попытка редактирования несуществующей заявки")
        fun editNonExistentLoanRequest_NotFound() {
            val nonExistentId = UUID.randomUUID()
            val editDto = EditRequestDto(
                amount = BigDecimal("10000000.00"),
                termMonths = 36,
                purposeId = draftPurpose.id!!,
                pledgeId = draftPledge.id!!,
                comment = "Комментарий"
            )

            assertThatThrownBy {
                loanRequestService.editLoanRequest(nonExistentId, editDto)
            }
                .isInstanceOf(RequestNotFoundException::class.java)
                .hasMessage("Сервер не может найти данные согласно запросу")
        }

        @Test
        @DisplayName("Попытка редактирования с несуществующим purposeId")
        fun editWithNonExistentPurposeId_BadRequest() {
            val request = TestFixtures.loanRequest().apply {
                requestId = null
                purpose = draftPurpose
                pledge = draftPledge
                status = draftStatus
                amount = BigDecimal("5000000.00")
                termMonths = 24
            }
            val saved = loanRequestRepository.save(request)

            val editDto = EditRequestDto(
                amount = BigDecimal("10000000.00"),
                termMonths = 36,
                purposeId = 999,
                pledgeId = draftPledge.id!!,
                comment = "Комментарий"
            )

            assertThatThrownBy {
                loanRequestService.editLoanRequest(saved.requestId!!, editDto)
            }
                .isInstanceOf(RuntimeException::class.java)
        }

        @Test
        @DisplayName("Попытка редактирования с несуществующим pledgeId")
        fun editWithNonExistentPledgeId_BadRequest() {

            val request = TestFixtures.loanRequest().apply {
                requestId = null
                purpose = draftPurpose
                pledge = draftPledge
                status = draftStatus
                amount = BigDecimal("5000000.00")
                termMonths = 24
            }
            val saved = loanRequestRepository.save(request)

            val editDto = EditRequestDto(
                amount = BigDecimal("10000000.00"),
                termMonths = 36,
                purposeId = draftPurpose.id!!,
                pledgeId = 999,
                comment = "Комментарий"
            )

            assertThatThrownBy {
                loanRequestService.editLoanRequest(saved.requestId!!, editDto)
            }
                .isInstanceOf(RuntimeException::class.java)
        }

    }

    @Nested
    @DisplayName("Тесты для получения данных при помощи пагинации")
    inner class CheckPaginationContent {


        @BeforeEach
        fun setUp() {
            loanRequestRepository.deleteAll()
            loanStatusRepository.deleteAll()

            loanStatusRepository.saveAll(
                listOf(
                    LoanStatus(id = 0, name = Status.DRAFT.toString(), description = "Draft"),
                    LoanStatus(id = 0, name = Status.DELETED.toString(), description = "Deleted"),
                    LoanStatus(id = 0, name = Status.APPROVED.toString(), description = "Approved")
                )
            )

            val draftStatus = loanStatusRepository.findByName(Status.DRAFT.toString())
                .orElseThrow { IllegalStateException("Статус DRAFT не найден") }

            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = draftStatus
                nameClient = "Ivan"
                innClient = "1234567890"
                okvedClient = "62.01"
                clientId = UUID.randomUUID()
                innClient = "7701234567"
            }

            loanRequestRepository.save(loanRequest)
        }

        @Test
        @DisplayName("должен вернуть корректный запрос")
        fun `should return paginated loan requests with filter`() {
            val loanRequestFilterPageDto = LoanRequestFilterPageDto(
                page = 1,
                pageSize = 20
            )
            val result = loanRequestService
                .getLoanDealsWithFilterAndPagination(loanRequestFilterPageDto)

            assertThat(result).isNotNull
            assertThat(result.totalItems).isEqualTo(1)
            assertThat(result.page).isEqualTo(1)
            assertThat(result.pageSize).isEqualTo(20)
            assertThat(result.totalPages).isEqualTo(1)
            assertThat(result.data).hasSize(1)

        }

        @Test
        @DisplayName("должен выбросить исключение при невалидном коротком ИНН")
        fun `should throw exception when filtered by invalid short INN`() {
            val loanRequestFilterPageDto = LoanRequestFilterPageDto(
                innClient = "1",
                page = 1,
                pageSize = 20
            )
            assertThatThrownBy {
                loanRequestService.getLoanDealsWithFilterAndPagination(loanRequestFilterPageDto)
            }.isInstanceOf(FilteredDataNotFoundException::class.java)
        }
    }

    @Nested
    @DisplayName("Интеграционные тесты сервиса для EP 4.2.2 статус 'Отказ по истечению срока действия без использования финансирования'")
    inner class ChangeLoanRequestStatuses {
        private val loanRequest = TestFixtures.loanRequest().apply { requestId = null }
        private lateinit var approvedStatus: LoanStatus
        private lateinit var requestId: UUID

        @BeforeEach
        fun init() {
            loanRequestRepository.deleteAll()
            loanStatusRepository.deleteAll()

            val draftStatus = LoanStatus(id = 0, name = Status.DRAFT.toString(), description = "Draft")
            approvedStatus = LoanStatus(id = 0, name = Status.APPROVED.toString(), description = "Approved")

            loanStatusRepository.saveAll(listOf(draftStatus, approvedStatus))

            val loanRequest = loanRequestRepository.save(loanRequest.apply { status = draftStatus })

            requestId = loanRequest.requestId!!
        }

        @Test
        @DisplayName("Успешное изменение статуса - 200 Ok")
        fun changeLoanRequestStatuses_Ok() {
            val validDto = ChangeStatusesRequestDto(
                loanRequestId = listOf(requestId),
                statusId = approvedStatus.id
            )

            loanRequestService.changeLoanRequestStatuses(validDto)

            val result = loanRequestRepository.findById(requestId).get()

            assertThat(result).isNotNull
            assertThat(result.status?.id).isEqualTo(approvedStatus.id)
        }

        @Test
        @DisplayName("Попытка изменения статуса несуществующей заявки")
        fun changeLoanRequestStatuses_NotFound() {
            val nonExistentId = UUID.randomUUID()

            val requestDto = ChangeStatusesRequestDto(
                loanRequestId = listOf(nonExistentId),
                statusId = approvedStatus.id
            )

            assertThatThrownBy {
                loanRequestService.changeLoanRequestStatuses(requestDto)
            }
                .isInstanceOf(EntityNotFoundException::class.java)
        }

        @Test
        @DisplayName("Ошибка при изменении статусов, когда 'Одна или несколько заявок не найдены'")
        fun changeLoanRequestStatuses_EntityNotFound() {
            val nonExistentId = UUID.randomUUID()

            val requestDto = ChangeStatusesRequestDto(
                loanRequestId = listOf(requestId, nonExistentId),
                statusId = approvedStatus.id
            )

            assertThatThrownBy {
                loanRequestService.changeLoanRequestStatuses(requestDto)
            }
                .isInstanceOf(EntityNotFoundException::class.java)
        }

    }

}
