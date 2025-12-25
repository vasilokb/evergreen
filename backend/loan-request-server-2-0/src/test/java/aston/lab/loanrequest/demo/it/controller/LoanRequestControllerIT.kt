package aston.lab.loanrequest.demo.it.controller

import aston.lab.loanrequest.demo.data.constant.FormOwnership
import aston.lab.loanrequest.demo.data.constant.Status
import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.model.LoanRequest
import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.demo.data.repository.LoanPledgeRepository
import aston.lab.loanrequest.demo.data.repository.LoanPurposeRepository
import aston.lab.loanrequest.demo.data.repository.LoanRequestRepository
import aston.lab.loanrequest.demo.data.repository.LoanStatusRepository
import aston.lab.loanrequest.demo.exception.LoanRequestStatusChangeException
import aston.lab.loanrequest.demo.exception.RequestNotFoundException
import aston.lab.loanrequest.demo.integration.limit.dto.request.LimitRequestLoanRequestIds
import aston.lab.loanrequest.demo.integration.limit.dto.response.LimitInfoResponseDto
import aston.lab.loanrequest.demo.integration.orchestrator.service.OrchestratorService
import aston.lab.loanrequest.demo.it.AbstractIntegrationTest
import aston.lab.loanrequest.demo.util.DictionaryUtil
import aston.lab.loanrequest.demo.util.TestFixtures
import aston.lab.loanrequest.dto.*
import aston.lab.loanrequest.dto.ErrorDto
import aston.lab.loanrequest.dto.LoanRequestDto
import aston.lab.loanrequest.dto.LoanRequestLimitResponseDto
import aston.lab.loanrequest.dto.MessageResponseDto
import aston.lab.loanrequest.dto.ChangeLoanRequestStatusResponseDto
import aston.lab.loanrequest.dto.ChangeStatusesRequestDto
import aston.lab.loanrequest.dto.EditRequestDto
import aston.lab.loanrequest.dto.EditResponseDto
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import jakarta.persistence.EntityNotFoundException
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.RequestBuilder
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.nio.charset.StandardCharsets
import java.util.*
import kotlin.test.assertEquals

class LoanRequestControllerIT(
    private val mvc: MockMvc,
    private val objMapper: ObjectMapper,
    private val loanRequestRepository: LoanRequestRepository,
    private val loanStatusRepository: LoanStatusRepository,
    private val loanPurposeRepository: LoanPurposeRepository,
    private val loanPledgeRepository: LoanPledgeRepository,
) : AbstractIntegrationTest() {

    @MockkBean
    private lateinit var orchestratorService: OrchestratorService

    @Nested
    @DisplayName("Тесты для создания заявки ЮЛ")
    open inner class CreateLoanRequest {

        @BeforeEach
        fun dropDbBefore() {
            loanRequestRepository.deleteAll()
        }

        @AfterEach
        fun dropDbAfter() {
            loanRequestRepository.deleteAll()
        }

        private val url = "/api/v1.0/loanrequest-service/loanrequest"


        @Test
        @DisplayName("Успешно создание заявки - 201 ОК")
        @Transactional
        open fun createLoanRequest_201() {
            val loanRequestDto = LoanRequestDto(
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

            val result = mvc.perform(
                post(url).contentType(MediaType.APPLICATION_JSON)
                    .content(objMapper.writeValueAsString(loanRequestDto))
            )
                .andExpect(status().isCreated)
                .andReturn()
            val response = objMapper.readValue(result.response.contentAsString, MessageResponseDto::class.java)
            assertEquals(response.message, "Заявка успешно создана")
            assertEquals(loanRequestRepository.findAll().size, 1)
            assertEquals(loanRequestRepository.findAll().toList()[0].status?.name ?: "Invalid", "DRAFT")
        }

        @ParameterizedTest
        @ValueSource(
            strings = [
                // 1.Отсутствует nameClient
                """{
        "clientId": "550e8400-e29b-41d4-a716-446655440000",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "1234567890",
        "ogrnClient": "1234567890123",
        "okvedClient": "62.01",
        "termMonths": 12,
        "amount": 100000,
        "purpose": "WORKING_CAPITAL",
        "pledge": "GUARANTEE_OF_FOUNDERS",
        "comment": "Дополнительные условия",
        "managerId": "550e8400-e29b-41d4-a716-446655440001"
    }""",

                // 2.Невалидный innClient (9 цифр)
                """{
        "clientId": "550e8400-e29b-41d4-a716-446655440000",
        "nameClient": "ООО ИТехнологии",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "123456789",
        "ogrnClient": "1234567890123",
        "okvedClient": "62.01",
        "termMonths": 12,
        "amount": 100000,
        "purpose": "WORKING_CAPITAL",
        "pledge": "GUARANTEE_OF_FOUNDERS",
        "comment": "Дополнительные условия",
        "managerId": "550e8400-e29b-41d4-a716-446655440001"
    }""",

                // 3.Невалидный ogrnClient (12 цифр)
                """{
        "clientId": "550e8400-e29b-41d4-a716-446655440000",
        "nameClient": "ООО ИТехнологии",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "1234567890",
        "ogrnClient": "123456789012",
        "okvedClient": "62.01",
        "termMonths": 12,
        "amount": 100000,
        "purpose": "WORKING_CAPITAL",
        "pledge": "GUARANTEE_OF_FOUNDERS",
        "comment": "Дополнительные условия",
        "managerId": "550e8400-e29b-41d4-a716-446655440001"
    }""",

                // 4.Невалидный termMonths (0)
                """{
        "clientId": "550e8400-e29b-41d4-a716-446655440000",
        "nameClient": "ООО ИТехнологии",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "1234567890",
        "ogrnClient": "1234567890123",
        "okvedClient": "62.01",
        "termMonths": 0,
        "amount": 100000,
        "purpose": "WORKING_CAPITAL",
        "pledge": "GUARANTEE_OF_FOUNDERS",
        "comment": "Дополнительные условия",
        "managerId": "550e8400-e29b-41d4-a716-446655440001"
    }""",

                // 5.Невалидный amount (9999)
                """{
        "clientId": "550e8400-e29b-41d4-a716-446655440000",
        "nameClient": "ООО ИТехнологии",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "1234567890",
        "ogrnClient": "1234567890123",
        "okvedClient": "62.01",
        "termMonths": 12,
        "amount": 9999,
        "purpose": "WORKING_CAPITAL",
        "pledge": "GUARANTEE_OF_FOUNDERS",
        "comment": "Дополнительные условия",
        "managerId": "550e8400-e29b-41d4-a716-446655440001"
    }""",

                // 6.Невалидный managerId
                """{
        "clientId": "550e8400-e29b-41d4-a716-446655440000",
        "nameClient": "ООО ИТехнологии",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "1234567890",
        "ogrnClient": "1234567890123",
        "okvedClient": "62.01",
        "termMonths": 12,
        "amount": 100000,
        "purpose": "WORKING_CAPITAL",
        "pledge": "GUARANTEE_OF_FOUNDERS",
        "comment": "Дополнительные условия",
        "managerId": "invalid-manager-uuid"
    }""",
                //  7.Невалидный clientId
                """{
        "clientId": "invalid-client-uuid",
        "nameClient": "ООО ИТехнологии",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "1234567890",
        "ogrnClient": "1234567890123",
        "okvedClient": "62.01",
        "termMonths": 12,
        "amount": 100000,
        "purpose": "WORKING_CAPITAL",
        "pledge": "GUARANTEE_OF_FOUNDERS",
        "comment": "Дополнительные условия",
        "managerId": "550e8400-e29b-41d4-a716-446655440001"
    }""",
                //  8.Невалидный purpose
                """{
        "clientId": "550e8400-e29b-41d4-a716-446655440000",
        "nameClient": "ООО ИТехнологии",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "1234567890",
        "ogrnClient": "1234567890123",
        "okvedClient": "62.01",
        "termMonths": 12,
        "amount": 100000,
        "purpose": "invalid",
        "pledge": "GUARANTEE_OF_FOUNDERS",
        "comment": "Дополнительные условия",
        "managerId": "550e8400-e29b-41d4-a716-446655440001"
    }""",
                //  9.Невалидный pledge
                """{
        "clientId": "550e8400-e29b-41d4-a716-446655440000",
        "nameClient": "ООО ИТехнологии",
        "formOwnership": "Общество с ограниченной ответственностью",
        "innClient": "1234567890",
        "ogrnClient": "1234567890123",
        "okvedClient": "62.01",
        "termMonths": 12,
        "amount": 100000,
        "purpose": "WORKING_CAPITAL",
        "pledge": "invalid",
        "comment": "Дополнительные условия",
        "managerId": "550e8400-e29b-41d4-a716-446655440001"
    }""",

            ]
        )
        @DisplayName("Переданы невалидные параметры - 400 BadRequest")
        fun createLoanRequest_400(jsonRequest: String) {

            val result = mvc.perform(
                post(url).contentType(MediaType.APPLICATION_JSON)
                    .content(objMapper.writeValueAsString(jsonRequest))
            )
                .andExpect(status().isBadRequest)
                .andReturn()
            val response = objMapper.readValue(result.response.contentAsString, ErrorDto::class.java)
            assertEquals(response.message, "Некорректный запрос. Проверьте параметры.")
            assertEquals(loanRequestRepository.findAll().size, 0)

        }

    }

    @Nested
    @DisplayName("Тесты для получения заявки ЮЛ EP 4.8")
    inner class GetLoanRequest {
        private val url = "/api/v1.0/loanrequest-service/search/"
        private val loanRequest = TestFixtures.loanRequest()

        @BeforeEach
        fun setUp() {
            loanRequest.requestId = null
            loanRequestRepository.deleteAll()
            loanRequestRepository.save(loanRequest)
        }

        @Test
        @DisplayName("Успешное получение информации о заявке на кредит ЮЛ")
        fun getLoanRequest_200() {
            mvc.perform(getRequest(loanRequest.requestId))
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.requestId").isNotEmpty)
                .andExpect(jsonPath("$.requestId").value(loanRequest.requestId.toString()))
                .andExpect(jsonPath("$.innClient").value(loanRequest.innClient))
                .andExpect(jsonPath("$.ogrnClient").value(loanRequest.ogrnClient))
        }

        @Test
        @DisplayName("Не найдена информация о заявке на кредит ЮЛ ")
        fun getLoanRequest_404() {
            mvc.perform(getRequest(UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect { result ->
                    val exception = result.resolvedException
                    assertThat(exception).isInstanceOf(EntityNotFoundException::class.java)
                    assertNotNull(exception)
                    assertTrue(exception?.message?.contains("Заявка c requestId") == true)
                    assertTrue(exception?.message?.contains("не найдена") == true)
                }
                .andExpect(
                    jsonPath("$.message").value("Сервер не может найти данные согласно запросу.")
                )
        }

        private fun getRequest(requestId: UUID?): RequestBuilder {
            return get(url + requestId)
                .characterEncoding(StandardCharsets.UTF_8)
        }
    }


    @Nested
    @DisplayName("Тесты для EP 4.3 Мониторинг состояния заявок")
    inner class GetLoanRequestsByClientId {
        private lateinit var limitServer: WireMockServer
        private lateinit var loanRequest: LoanRequest
        private lateinit var REQUEST_ID: UUID
        private lateinit var CLIENT_ID: UUID
        private var STATUS_ID: Int = 0
        private lateinit var limitInfoResponseDto: List<LimitInfoResponseDto>
        private lateinit var actual: LoanRequestLimitResponseDto
        private lateinit var loanRequestIds: LimitRequestLoanRequestIds

        private val URL = "/api/v1.0/loanrequest-service/status"

        @BeforeEach
        fun init() {
            limitServer = WireMockServer(WireMockConfiguration.options().port(8072))
            limitServer.start()

            val entity = TestFixtures.loanRequest()
            loanRequestRepository.deleteAll()
            entity.requestId = null
            loanRequest = loanRequestRepository.saveAndFlush(entity)

            REQUEST_ID = loanRequest.requestId!!
            CLIENT_ID = loanRequest.clientId
            STATUS_ID = loanRequest.status?.id!!

            limitInfoResponseDto = listOf(
                LimitInfoResponseDto(
                    UUID.randomUUID(),
                    loanRequest.requestId!!,
                    BigDecimal.valueOf(300000),
                    150000,
                    24
                )
            )

            actual = LoanRequestLimitResponseDto(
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
                limitInfoResponseDto[0].approvedAmount,
                limitInfoResponseDto[0].approvedTermMonths
            )

            loanRequestIds = LimitRequestLoanRequestIds(listOf(REQUEST_ID))
        }

        @AfterEach
        fun tearDown() {
            limitServer.stop()
        }

        @Test
        fun `when statusId is null then findByClientId is called`() {
            getLimitInfo(loanRequestIds, limitInfoResponseDto)

            mvc.get(URL) {
                param("clientId", CLIENT_ID.toString())
                accept = MediaType.APPLICATION_JSON
            }.andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$[0].mainRequestId") { value(actual.mainRequestId.toString()) }
                jsonPath("$[0].loanRequestId") { value(actual.loanRequestId.toString()) }
                jsonPath("$[0].nameClient") { value(actual.nameClient) }
                jsonPath("$[0].innClient") { value(actual.innClient) }
                jsonPath("$[0].amount") { value(actual.amount.toString()) }
                jsonPath("$[0].termMonths") { value(actual.termMonths.toString()) }
                jsonPath("$[0].purpose") { value(actual.purpose.toString()) }
                jsonPath("$[0].createDate") { value(actual.createDate.toString()) }
                jsonPath("$[0].status") { value(actual.status.toString()) }
                jsonPath("$[0].closeDate") { value(actual.closeDate.toString()) }
                jsonPath("$[0].approvedAmount") { value(actual.approvedAmount.toString()) }
                jsonPath("$[0].approvedTermMonths") { value(actual.approvedTermMonths.toString()) }
            }

            limitServer.verify(
                WireMock.postRequestedFor(WireMock.urlPathEqualTo("/api/v1.0/limit-service/limit"))
                    .withRequestBody(WireMock.equalToJson(objMapper.writeValueAsString(loanRequestIds)))
            )
        }

        @Test
        fun `when statusId is not null then findByClientIdAndStatusId is called`() {
            getLimitInfo(loanRequestIds, limitInfoResponseDto)

            mvc.get(URL) {
                param("clientId", CLIENT_ID.toString())
                param("statusId", STATUS_ID.toString())
                accept = MediaType.APPLICATION_JSON
            }.andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$[0].mainRequestId") { value(actual.mainRequestId.toString()) }
                jsonPath("$[0].loanRequestId") { value(actual.loanRequestId.toString()) }
                jsonPath("$[0].nameClient") { value(actual.nameClient) }
                jsonPath("$[0].innClient") { value(actual.innClient) }
                jsonPath("$[0].amount") { value(actual.amount.toString()) }
                jsonPath("$[0].termMonths") { value(actual.termMonths.toString()) }
                jsonPath("$[0].purpose") { value(actual.purpose.toString()) }
                jsonPath("$[0].createDate") { value(actual.createDate.toString()) }
                jsonPath("$[0].status") { value(actual.status.toString()) }
                jsonPath("$[0].closeDate") { value(actual.closeDate.toString()) }
                jsonPath("$[0].approvedAmount") { value(actual.approvedAmount.toString()) }
                jsonPath("$[0].approvedTermMonths") { value(actual.approvedTermMonths.toString()) }
            }

            limitServer.verify(
                WireMock.postRequestedFor(WireMock.urlPathEqualTo("/api/v1.0/limit-service/limit"))
                    .withRequestBody(WireMock.equalToJson(objMapper.writeValueAsString(loanRequestIds)))
            )
        }

        @Test
        fun `when statusId is null then findByClientId is called and returns empty limits`() {
            getLimitInfoWithEmptyList(loanRequestIds)

            mvc.get(URL) {
                param("clientId", CLIENT_ID.toString())
                accept = MediaType.APPLICATION_JSON
            }.andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$[0].mainRequestId") { value(actual.mainRequestId.toString()) }
                jsonPath("$[0].loanRequestId") { value(actual.loanRequestId.toString()) }
                jsonPath("$[0].nameClient") { value(actual.nameClient) }
                jsonPath("$[0].innClient") { value(actual.innClient) }
                jsonPath("$[0].amount") { value(actual.amount.toString()) }
                jsonPath("$[0].termMonths") { value(actual.termMonths.toString()) }
                jsonPath("$[0].purpose") { value(actual.purpose.toString()) }
                jsonPath("$[0].createDate") { value(actual.createDate.toString()) }
                jsonPath("$[0].status") { value(actual.status.toString()) }
                jsonPath("$[0].closeDate") { value(actual.closeDate.toString()) }
                jsonPath("$[0].approvedAmount") { value(null) }
                jsonPath("$[0].approvedTermMonths") { value(null) }
            }

            limitServer.verify(
                WireMock.postRequestedFor(WireMock.urlPathEqualTo("/api/v1.0/limit-service/limit"))
                    .withRequestBody(WireMock.equalToJson(objMapper.writeValueAsString(loanRequestIds)))
            )
        }

        @Test
        fun `when loanRequests is empty then EntityNotFoundException is thrown`() {
            mvc.get(URL) {
                param("clientId", UUID.randomUUID().toString())
                accept = MediaType.APPLICATION_JSON
            }.andExpect {
                status { isNotFound() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$.message") { value("Сервер не может найти данные согласно запросу.") }
            }
        }

        @Test
        fun `when limit service returns 500 then ServerException is thrown`() {
            getLimitInfoWithServerError(loanRequestIds)

            mvc.get(URL) {
                param("clientId", CLIENT_ID.toString())
                accept = MediaType.APPLICATION_JSON
            }.andExpect {
                status { isInternalServerError() }
                content { contentType(MediaType.APPLICATION_JSON) }
                jsonPath("$.message") { value("Ошибка сервера. Повторите попытку запроса позже.") }
            }

            limitServer.verify(
                WireMock.postRequestedFor(WireMock.urlPathEqualTo("/api/v1.0/limit-service/limit"))
                    .withRequestBody(WireMock.equalToJson(objMapper.writeValueAsString(loanRequestIds)))
            )
        }

        @Throws(JsonProcessingException::class)
        private fun getLimitInfo(requestDto: LimitRequestLoanRequestIds, responseDto: List<LimitInfoResponseDto>) {
            limitServer.stubFor(
                WireMock.post(WireMock.urlPathEqualTo("/api/v1.0/limit-service/limit"))
                    .withRequestBody(WireMock.equalToJson(objMapper.writeValueAsString(requestDto)))
                    .willReturn(
                        WireMock.ok()
                            .withHeader("Content-Type", "application/json")
                            .withBody(objMapper.writeValueAsString(responseDto))
                    )
            )
        }

        @Throws(JsonProcessingException::class)
        private fun getLimitInfoWithEmptyList(requestDto: LimitRequestLoanRequestIds) {
            limitServer.stubFor(
                WireMock.post(WireMock.urlPathEqualTo("/api/v1.0/limit-service/limit"))
                    .withRequestBody(WireMock.equalToJson(objMapper.writeValueAsString(requestDto)))
                    .willReturn(
                        WireMock.ok()
                            .withHeader("Content-Type", "application/json")
                            .withBody(objMapper.writeValueAsString(emptyList<LimitInfoResponseDto>()))
                    )
            )
        }

        @Throws(JsonProcessingException::class)
        private fun getLimitInfoWithServerError(requestDto: LimitRequestLoanRequestIds) {
            limitServer.stubFor(
                WireMock.post(WireMock.urlPathEqualTo("/api/v1.0/limit-service/limit"))
                    .withRequestBody(WireMock.equalToJson(objMapper.writeValueAsString(requestDto)))
                    .willReturn(
                        WireMock.serverError()
                            .withHeader("Content-Type", "application/json")
                            .withBody("""{"error":"Internal Server Error"}""")
                    )
            )
        }

    }

    @Nested
    @DisplayName("Тесты для EP 4.10 Удаление заявки в статусе 'Черновик'")
    inner class DeleteLoanRequest {

        private val url = "/api/v1.0/loanrequest-service/{requestId}"

        @BeforeEach
        fun setUp() {
            loanRequestRepository.deleteAll()


            val draftStatus = loanStatusRepository.findByName(Status.DRAFT.toString())
                .orElseGet {
                    loanStatusRepository.save(
                        LoanStatus(
                            id = 0,
                            name = Status.DRAFT.toString(),
                            description = Status.DRAFT.description
                        )
                    )
                }

            val deletedStatus = loanStatusRepository.findByName(Status.DELETED.toString())
                .orElseGet {
                    loanStatusRepository.save(
                        LoanStatus(
                            id = 0,
                            name = Status.DELETED.toString(),
                            description = Status.DELETED.description
                        )
                    )
                }
            val approvedStatus = loanStatusRepository.findByName(Status.APPROVED.toString())
                .orElseGet {
                    loanStatusRepository.save(
                        LoanStatus(
                            id = 0,
                            name = Status.APPROVED.toString(),
                            description = Status.APPROVED.description
                        )
                    )
                }

            loanStatusRepository.saveAll(listOf(draftStatus, deletedStatus, approvedStatus))
        }

        @Test
        @DisplayName("Успешное удаление заявки в статусе DRAFT")
        fun deleteDraftLoanRequest_Success() {
            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.DRAFT.toString())
                    .orElseThrow { IllegalStateException("Статус DRAFT не найден в БД") }
            }
            val savedRequest = loanRequestRepository.save(loanRequest)


            val result = mvc.perform(
                patch(url, savedRequest.requestId)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andReturn()

            val response = objMapper.readValue(
                result.response.contentAsString,
                ChangeLoanRequestStatusResponseDto::class.java
            )
            assertEquals("Статус заявки успешно изменен", response.message)

            val expectedDeletedStatus = loanStatusRepository.findByName(Status.DELETED.toString())
                .orElseThrow { IllegalStateException("Статус DELETED не найден") }

            val updatedRequest = loanRequestRepository.findById(savedRequest.requestId!!).orElseThrow()
            assertEquals(expectedDeletedStatus.id, updatedRequest.status?.id)
        }

        @Test
        @DisplayName("Попытка удалить заявку не в статусе DRAFT")
        fun deleteNonDraftLoanRequest_BadRequest() {
            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.APPROVED.toString())
                    .orElseThrow { IllegalStateException("Статус APPROVED не найден в БД") }
            }
            val savedRequest = loanRequestRepository.save(loanRequest)

            mvc.perform(
                patch(url, savedRequest.requestId)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("Попытка удалить несуществующую заявку")
        fun deleteNonExistentLoanRequest_NotFound() {
            val nonExistentId = UUID.randomUUID()

            mvc.perform(
                patch(url, nonExistentId)
                    .contentType(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isNotFound)
        }

    }

    @Nested
    @DisplayName("Тесты для EP 4.6 Скачивание документов по заявке")
    inner class CheckPdfContent {

        private val url = "/api/v1.0/loanrequest-service/documents/download"

        @BeforeEach
        fun setUp() {
            loanRequestRepository.deleteAll()

            val draftStatus = loanStatusRepository.findByName(Status.DRAFT.toString())
                .orElseGet {
                    loanStatusRepository.save(
                        LoanStatus(
                            id = 1,
                            name = Status.DRAFT.toString(),
                            description = Status.DRAFT.description
                        )
                    )
                }

            loanStatusRepository.save(draftStatus)
        }

        @Test
        @DisplayName("Должен вернуть PDF документ с корректными заголовками")
        fun `should return pdf document with correct headers`() {

            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.DRAFT.toString())
                    .orElseThrow { IllegalStateException("Статус DRAFT не найден в БД") }
            }
            val savedRequest = loanRequestRepository.save(loanRequest)

            mvc.perform(
                get(url)
                    .param("requestId", savedRequest.requestId!!.toString())
            )
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(
                    header().string(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"document-${savedRequest.requestId}.pdf\""
                    )
                )
                .andExpect(header().exists(HttpHeaders.CONTENT_LENGTH))
        }

        @Test
        @DisplayName("Должен вернуть непустой PDF документ")
        fun `should return non-empty pdf document`() {
            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.DRAFT.toString())
                    .orElseThrow { IllegalStateException("Статус DRAFT не найден в БД") }
            }
            val savedRequest = loanRequestRepository.save(loanRequest)

            mvc.perform(
                get(url)
                    .param("requestId", savedRequest.requestId!!.toString())
            )
                .andExpect(status().isOk)
                .andExpect { result ->
                    val content = result.response.contentAsByteArray
                    assertThat(content).isNotEmpty
                    assertThat(content.size).isGreaterThan(0)
                }
        }

        @Test
        @DisplayName("Должен вернуть 404 когда заявка не найдена")
        fun `should return 404 when loan request not found`() {

            mvc.perform(
                get(url)
                    .param("requestId", UUID.randomUUID().toString()) // ← Добавьте параметр
            )
                .andExpect(status().isNotFound)
        }

        @Test
        @DisplayName("Должен вернуть PDF для заявки в статусе APPROVED")
        fun `should return pdf for approved status loan request`() {
            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.APPROVED.toString())
                    .orElseThrow { IllegalStateException("Статус DRAFT не найден в БД") }
            }
            val savedRequest = loanRequestRepository.save(loanRequest)

            mvc.perform(
                get(url)
                    .param("requestId", savedRequest.requestId!!.toString())
            )
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
        }

    }

    @Nested
    @DisplayName("Тесты для EP 4.4 редактирования заявки на кредит")
    inner class EditLoanRequest {

        private val url = "/api/v1.0/loanrequest-service/edit/{requestId}"

        @BeforeEach
        fun setUp() {
            loanRequestRepository.deleteAll()

            val draftStatus = LoanStatus(id = 1, name = "DRAFT", description = "Черновик")
            val pledge = LoanPledge(id = 1, name = "GUARANTEE_OF_FOUNDERS", description = "Поручительство учредителей")
            val purpose = LoanPurpose(id = 1, name = "WORKING_CAPITAL", description = "Пополнение оборотных средств")

            loanStatusRepository.save(draftStatus)
            loanPledgeRepository.save(pledge)
            loanPurposeRepository.save(purpose)
        }

        @Test
        @DisplayName("Успешное редактирование заявки")
        fun editLoanRequest_Success() {
            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.DRAFT.toString())
                    .orElseThrow { IllegalStateException("Статус DRAFT не найден") }
            }
            val savedRequest = loanRequestRepository.save(loanRequest)

            val editDto = EditRequestDto(
                amount = BigDecimal("1500000.00"),
                comment = "Новый комментарий",
                pledgeId = 1,
                purposeId = 1,
                termMonths = 24
            )

            val result = mvc.perform(
                put(url, savedRequest.requestId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objMapper.writeValueAsString(editDto))
            )
                .andExpect(status().isOk)
                .andReturn()

            val response = objMapper.readValue(
                result.response.contentAsString,
                EditResponseDto::class.java
            )

            assertEquals("Loan request updated successfully.", response.message)
            assertEquals("1500000.00", response.updatedData.amount.toString())
            assertEquals("Новый комментарий", response.updatedData.comment)
            assertEquals("Пополнение оборотных средств", response.updatedData.purpose)
            assertEquals("Поручительство учредителей", response.updatedData.pledge)
            assertEquals(24, response.updatedData.termMonths)
        }

        @Test
        @DisplayName("Попытка редактирования несуществующей заявки")
        fun editNonExistentLoanRequest_NotFound() {
            val nonExistentId = UUID.randomUUID()
            val editDto = EditRequestDto(
                amount = BigDecimal("1500000.00"),
                comment = "Test",
                pledgeId = 1,
                purposeId = 1,
                termMonths = 12
            )

            mvc.perform(
                put(url, nonExistentId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objMapper.writeValueAsString(editDto))
            )
                .andExpect(status().isNotFound)
        }

        @Test
        @DisplayName("Попытка редактирования с несуществующим pledgeId")
        fun editWithInvalidPledgeId_BadRequest() {
            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.DRAFT.toString())
                    .orElseThrow { IllegalStateException("Статус DRAFT не найден") }
            }
            val savedRequest = loanRequestRepository.save(loanRequest)

            val editDto = EditRequestDto(
                amount = BigDecimal("100000.00"),
                comment = "Test",
                pledgeId = 999,
                purposeId = 1,
                termMonths = 12
            )

            mvc.perform(
                put(url, savedRequest.requestId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objMapper.writeValueAsString(editDto))
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("Попытка редактирования с несуществующим purposeId")
        fun editWithInvalidPurposeId_BadRequest() {
            val loanRequest = TestFixtures.loanRequest().apply {
                requestId = null
                status = loanStatusRepository.findByName(Status.DRAFT.toString())
                    .orElseThrow { IllegalStateException("Статус DRAFT не найден") }
            }
            val savedRequest = loanRequestRepository.save(loanRequest)

            val editDto = EditRequestDto(
                amount = BigDecimal("100000.00"),
                comment = "Test",
                pledgeId = 1,
                purposeId = 999,
                termMonths = 12
            )

            mvc.perform(
                put(url, savedRequest.requestId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objMapper.writeValueAsString(editDto))
            )
                .andExpect(status().isBadRequest)
        }

    }

    @Nested
    @DisplayName("Тесты для метода getInformationPaginationLoanRequest EP 4.15")
    inner class GetLoanRequestWithPaginationAndFilterTest {

        private val URI = "/api/v1.0/loanrequest-service/loanrequest"

        private val loanRequest = TestFixtures.loanRequest()

        @BeforeEach
        fun setUp() {
            loanRequest.requestId = null
            loanRequestRepository.deleteAll()
            loanRequestRepository.save(loanRequest)
        }


        @Test
        @DisplayName("Успешный запрос со всеми параметрами")
        fun `should return 200 with all valid parameters`() {

            mvc.perform(
                get(URI)
                    .param("page", "1")
                    .param("pageSize", "20")
                    .accept(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.pageSize").value(20))
                .andExpect(jsonPath("$.data[0].requestId").exists())
                .andExpect(jsonPath("$.data[0].innClient").value(loanRequest.innClient))
                .andExpect(jsonPath("$.data[0].mainRequestId").value(loanRequest.mainRequestId))
                .andExpect(jsonPath("$.data[0].nameClient").value(loanRequest.nameClient))
                .andExpect(jsonPath("$.data[0].amount").value(loanRequest.amount.toDouble()))
                .andExpect(jsonPath("$.data[0].termMonths").value(36))
                .andExpect(jsonPath("$.data[0].purposeId").exists())
                .andExpect(jsonPath("$.data[0].createDate").exists())
                .andExpect(jsonPath("$.data[0].statusId").exists())

        }

        @Test
        @DisplayName("Успешная фильтрация по диапазону сумм")
        fun `should return 200 when filtered by amount range`() {
            loanRequest.amount - BigDecimal("100000.00")
            loanRequest.amount + BigDecimal("100000.00")

            mvc.perform(
                get(URI)
                    .param("amount", loanRequest.amount.toString())
                    .param("page", "1")
                    .param("pageSize", "20")
                    .accept(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.data[0].amount").value(loanRequest.amount.toDouble()))
        }

        @Test
        @DisplayName("Успешная фильтрация по диапазону дат")
        fun `should return 200 when filtered by date range`() {
            val createDate = loanRequest.createDate.toLocalDate()
            val dateFrom = createDate.minusDays(1)
            val dateTo = createDate.plusDays(1)

            mvc.perform(
                get(URI)
                    .param("createDateFrom", dateFrom.toString())
                    .param("createDateTo", dateTo.toString())
                    .param("page", "1")
                    .param("pageSize", "20")
                    .accept(MediaType.APPLICATION_JSON)
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.totalItems").value(1))
        }
    }

    @Nested
    @DisplayName("Интеграционные тесты для EP 4.2.2 статус 'Отказ по истечению срока действия без использования финансирования'")
    inner class ChangeLoanRequestStatuses {
        private val url = "/api/v1.0/loanrequest-service/change-statuses"
        private val loanRequest = TestFixtures.loanRequest().apply { requestId = null }

        @BeforeEach
        fun init() {
            loanRequestRepository.deleteAll()
        }

        @Test
        @DisplayName("Успешное изменение статуса полученных заявок - 200 Ok")
        fun changeLoanRequestStatuses_Ok() {
            val savedRequest = loanRequestRepository.save(loanRequest)
            val requestId = savedRequest.requestId!!

            val validDto = ChangeStatusesRequestDto(
                loanRequestId = listOf(requestId),
                statusId = 2
            )

            mvc.perform(patch(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objMapper.writeValueAsString(validDto))
            )
                .andExpect(status().isOk)
                .andReturn()

            val statusId = loanRequestRepository.findById(requestId)
                .map { it.status?.id }
                .orElse(null)

            assertNotNull(statusId)
            assertThat(statusId).isEqualTo(validDto.statusId)
        }

        @ParameterizedTest
        @ValueSource(
            strings = [
                """{
                    "loanRequestId": ["Invalid-UUID"],
                    "statusId": 4
                    }""",

                """{
                    "loanRequestId": ["85ac165c-ff55-492f-9a60-a66a1f8666a2"],
                    "statusId": null
                    }""",

                """{
                    "statusId": 4
                    }""",

                """{
                    "loanRequestId": ["a022d9c1-03b4-489e-9d80-8531c597eacf"],
                    }""",

                """{
                    "loanRequestId": ["Invalid-UUID"],
                    "statusId": null
                    }""",
            ]
        )
        @DisplayName("Проверка невалидных и отсутствующих обязательных параметров - 400 Bad Request")
        fun changeLoanRequestStatuses_BadRequest(jsonRequest: String) {
            val result = mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonRequest)
            )
                .andExpect(status().isBadRequest)
                .andReturn()

            val response = objMapper.readValue(result.response.contentAsString, ErrorDto::class.java)
            assertNotNull(response)
        }

        @ParameterizedTest
        @ValueSource(
            strings = [
                """{
                    "loanRequestId": ["85ac165c-ff55-492f-9a60-a66a1f8666a2", "a022d9c1-03b4-489e-9d80-8531c597eacf"],
                    "statusId": 4
                    }""",

                """{
                    "loanRequestId": ["85ac165c-ff55-492f-9a60-a66a1f8666a5"],
                    "statusId": 4
                    }""",
            ]
        )
        @DisplayName("Одна или несколько заявок не найдены - 404 Not Found")
        fun changeLoanRequestStatuses_NotFound(jsonRequest: String) {
            val result = mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonRequest)
            )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect { result ->
                    val exception = result.resolvedException
                    assertThat(exception).isInstanceOf(EntityNotFoundException::class.java)
                    assertNotNull(exception)
                }
        }

    }

    @Nested
    @DisplayName("Тесты для метода sendRequestOnReview")
    inner class SendRequestOnReviewTests {
        private val url = "/api/v1.0/loanrequest-service/send/"
        private val loanRequest = TestFixtures.loanRequest()

        @BeforeEach
        fun setUp() {
            loanRequest.requestId = null
            loanRequest.status = loanStatusRepository.findByName("DRAFT").get();
            loanRequestRepository.deleteAll()
            loanRequestRepository.save(loanRequest)
        }

        @Test
        @DisplayName("Успешное отправка заявки на рассмотрение (статус DRAFT)")
        fun sendRequestOnReview_200() {
            every { orchestratorService.startLoanRequestApproval(any()) } returns Unit;            val result = mvc.perform(postRequest(loanRequest.requestId))
                .andExpect(status().isOk)
                .andReturn()

            val response =
                objMapper.readValue(result.response.contentAsString, LoanRequestUnderReviewResponseDto::class.java)
            assertEquals(loanRequest.requestId, response.requestId)
        }

        @Test
        @DisplayName("404. Не найдена заявка на кредит ЮЛ ")
        fun sendRequestOnReview_404() {
            mvc.perform(postRequest(UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect { result ->
                    val exception = result.resolvedException
                    assertThat(exception).isInstanceOf(RequestNotFoundException::class.java)
                    assertNotNull(exception)
                    assertEquals("Сервер не может найти данные согласно запросу.", exception?.message)
                }
                .andExpect(
                    jsonPath("$.message").value("Сервер не может найти данные согласно запросу.")
                )
        }

        @Test
        @DisplayName("400. Заявка не находится в статусе 'DRAFT'")
        fun sendRequestOnReview_400() {
            loanRequest.status = loanStatusRepository.findByName("APPROVED").get();

            mvc.perform(postRequest(loanRequest.requestId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect { result ->
                    val exception = result.resolvedException
                    assertThat(exception).isInstanceOf(LoanRequestStatusChangeException::class.java)
                    assertNotNull(exception)
                    assertEquals("Некорректный запрос, заявка не находится в статусе 'DRAFT'", exception?.message)
                }
                .andExpect(
                    jsonPath("$.message").value("Некорректный запрос. Проверьте параметры.")
                )
        }

        private fun postRequest(requestId: UUID?): RequestBuilder {
            return post(url + requestId)
                .characterEncoding(StandardCharsets.UTF_8)
        }
    }


}
