package aston.lab.loandealserver.controller

import aston.lab.loandealserver.common.MessageKeys
import aston.lab.loandealserver.dto.AgreementStatusUpdate
import aston.lab.loandealserver.dto.ChangeLoanDealRequestDto
import aston.lab.loandealserver.dto.ChangeLoanDealResponseDto
import aston.lab.loandealserver.dto.ChangeLoanDealStatusRequestDto
import aston.lab.loandealserver.dto.ChangeLoanDealStatusResponseDto
import aston.lab.loandealserver.dto.CheckDealsExistenceResponseDto
import aston.lab.loandealserver.dto.GetLoanDealInfoResponseDto
import aston.lab.loandealserver.dto.GetLoanDealResponseDto
import aston.lab.loandealserver.dto.GetLoanDealsByInnClientRequestDto
import aston.lab.loandealserver.dto.GetLoanDealsResponseDto
import aston.lab.loandealserver.dto.LoanDealAutofillResponseDto
import aston.lab.loandealserver.dto.LoanDealDto
import aston.lab.loandealserver.dto.LoanDealResponseDto
import aston.lab.loandealserver.dto.LoanDealUpdateStatusResponseDto
import aston.lab.loandealserver.dto.SendDealForApprovalRequestDto
import aston.lab.loandealserver.dto.SendDealForApprovalResponseDto
import aston.lab.loandealserver.exception.LoanDealNotFoundException
import aston.lab.loandealserver.exception.LoanDealStatusValidationException
import jakarta.persistence.EntityNotFoundException
import kotlin.test.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mockito
import org.mockito.Mockito.doThrow
import org.mockito.kotlin.any
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.Locale
import java.util.UUID
import kotlin.test.assertEquals

class LoanDealControllerTest : AbstractMvcTest() {

    @Nested
    @DisplayName(value = "ЕП 6.7 Реестр кредитных сделок и использование фильтрации")
    inner class GetLoanDealsWithFilterAndPaginationTest {

        private val responseDto =
            GetLoanDealsResponseDto().apply {
                data = emptyList<GetLoanDealResponseDto>()
                totalItems = 10
                totalPages = 2
                page = 1
                pageSize = 20
            }

        private val URI = "/api/v1.0/loandeal-service/deals"
        private val params =
            "?creditNumber=EVG-0101-0001-001" +
                    "&nameClient=ООО%20ИТекстиль" +
                    "&innClient=3664069315" +
                    "&approvedAmount=3500000.00" +
                    "&takenAmount=1500000.00" +
                    "&approvedRate=13.00" +
                    "&termTranche=12" +
                    "&createDateFrom=2024-12-26T12:34:56Z" +
                    "&createDateTo=2024-12-27T12:34:56Z" +
                    "&remainingAmount=2000000.00" +
                    "&status=ISSUED" +
                    "&agreement=true" +
                    "&agreementStatus=AGREED" +
                    "&page=1" +
                    "&pageSize=20" +
                    "&sortBy=createDate" +
                    "&sortDirection=desc"

        @Test
        @DisplayName("Успешный запрос со всеми параметрами")
        fun getLoanDealsWithFilterAndPagination_should_return_200_when_params_is_valid() {
            whenever(loanDealService.getLoanDealsWithFilterAndPagination(any()))
                .thenReturn(responseDto)

            mockMvc.perform(get(URI + params)).andExpect(status().is2xxSuccessful).andExpect { result ->
                val response = result.response.contentAsString
                val expectedResponse = objectMapper.writeValueAsString(responseDto)
                assertEquals(expectedResponse, response)
            }
        }

        @Test
        @DisplayName("Успешный запрос без параметров")
        fun getLoanDealsWithFilterAndPagination_should_return_200_with_no_params() {
            whenever(loanDealService.getLoanDealsWithFilterAndPagination(any()))
                .thenReturn(responseDto)

            mockMvc.perform(get(URI)).andExpect(status().is2xxSuccessful).andExpect { result ->
                val response = result.response.contentAsString
                val expectedResponse = objectMapper.writeValueAsString(responseDto)
                assertEquals(expectedResponse, response)
            }
        }

        @Test
        @DisplayName("Успешный запрос с частью параметров")
        fun getLoanDealsWithFilterAndPagination_should_return_200_with_part_of_params() {
            whenever(loanDealService.getLoanDealsWithFilterAndPagination(any()))
                .thenReturn(responseDto)

            val partParams =
                "?creditNumber=EVG-0101-0001-001" +
                        "&nameClient=ООО%20ИТекстиль" +
                        "&innClient=3664069315"
            mockMvc.perform(get(URI + partParams)).andExpect(status().is2xxSuccessful).andExpect { result ->
                val response = result.response.contentAsString
                val expectedResponse = objectMapper.writeValueAsString(responseDto)
                assertEquals(expectedResponse, response)
            }
        }

        @ParameterizedTest
        @ValueSource(strings = ["366406931a", "366406", "3664069315123456789", "3664069 15"])
        @DisplayName("Ошибка валидации параметра ИНН")
        fun getLoanDealsWithFilterAndPagination_when_inn_not_valid(innClient: String) {
            val partParams = "?innClient=${innClient}"
            mockMvc.perform(get(URI + partParams)).andExpect(status().is4xxClientError)
        }

        @Test
        @DisplayName("Ошибка валидации параметров с ограниченным выбором строковых значений")
        fun getLoanDealsWithFilterAndPagination_when_string_enum_not_valid() {
            val partParams = "?status=NOT_VALID"
            mockMvc.perform(get(URI + partParams)).andExpect(status().is4xxClientError)
        }

        @Test
        @DisplayName("Ошибка валидации параметров с ограниченным выбором числовых значений")
        fun getLoanDealsWithFilterAndPagination_when_int_enum_not_valid() {
            val partParams = "?pageSize=25"
            mockMvc.perform(get(URI + partParams)).andExpect(status().is4xxClientError)
        }

        @Test
        @DisplayName("Ошибка валидации минимума страниц")
        fun getLoanDealsWithFilterAndPagination_when_page_not_valid() {
            val partParams = "?page=0"
            mockMvc.perform(get(URI + partParams)).andExpect(status().is4xxClientError)
        }
    }

    @Nested
    @DisplayName("ЕП 6,4 Создать сделку на кредит")
    inner class CreateLoanDealTest {

        private val loanDealDto = LoanDealDto().apply {
            limitId = UUID.randomUUID()
            mainRequestId = UUID.randomUUID().toString()
            subRequestId = "111000001003-123"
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
            comment = "Готовность предоставления залогового обеспечения"
        }

        private val responseDto = LoanDealResponseDto()
            .apply {
                dealId = UUID.randomUUID().toString()
                message = messageSource.getMessage(
                    MessageKeys.LOAN_DEAL_CREATE_SUCCESS,
                    null,
                    Locale.getDefault()
                )
            }

        private val URI = "/api/v1.0/loandeal-service/loandeal"

        @Test
        @DisplayName("Успешное создание сделки")
        fun createLoanDeal_should_return_201_CREATED_when_request_is_valid() {

            whenever(loanDealService.createLoanRequest(any())).thenReturn(responseDto)

            mockMvc.perform(
                post(URI)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(loanDealDto))
            )
                .andExpect(status().isCreated)
                .andExpect { result ->
                    val response = result.response.contentAsString
                    val expectedResponse = objectMapper.writeValueAsString(responseDto)
                    assertEquals(expectedResponse, response)
                }

        }

        @Test
        @DisplayName("Попытка создать сделку с невалидными параметрами")
        fun createLoanDeal_should_return_400_BAD_REQUEST_when_request_is_invalid() {

            val invalidLoanDealDto = LoanDealDto().apply {
                limitId = UUID.randomUUID()
                mainRequestId = UUID.randomUUID().toString()
                subRequestId = "111000001003-123"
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

            val responseDto =
                LoanDealResponseDto().apply {
                    dealId = UUID.randomUUID().toString()
                    message = "Сделка успешно создана"
                }

            val URI = "/api/v1.0/loandeal-service/loandeal"

            @Test
            @DisplayName("Успешное создание сделки")
            fun createLoanDeal_should_return_201_CREATED_when_request_is_valid() {

                whenever(loanDealService.createLoanRequest(any())).thenReturn(responseDto)

                mockMvc
                    .perform(
                        post(URI)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loanDealDto))
                    )
                    .andExpect(status().isCreated)
                    .andExpect { result ->
                        val response = result.response.contentAsString
                        val expectedResponse = objectMapper.writeValueAsString(responseDto)
                        assertEquals(expectedResponse, response)
                    }
            }

            @Test
            @DisplayName("Попытка создать сделку с невалидными параметрами")
            fun createLoanDeal_should_return_400_BAD_REQUEST_when_request_is_invalid() {

                val invalidLoanDealDto =
                    LoanDealDto().apply {
                        limitId = UUID.randomUUID()
                        mainRequestId = UUID.randomUUID().toString()
                        subRequestId = "111000001003-123"
                        takenAmount = 100000.00
                        approvedTermMonths = 200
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
                        comment = "comment"
                    }

                mockMvc
                    .perform(
                        post(URI)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidLoanDealDto))
                    )
                    .andExpect(status().isBadRequest)
            }

            @Test
            @DisplayName("Ошибка сервера")
            fun createLoanDeal_should_return_500_INTERNAL_SERVER_ERROR_when_service_throws_exception() {

                whenever(loanDealService.createLoanRequest(any()))
                    .thenThrow(RuntimeException("Service error"))

                val result =
                    mockMvc.perform(
                        post(URI)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loanDealDto))
                    )

                result.andExpect(status().isInternalServerError)

                verify(loanDealService).createLoanRequest(any())
            }

            @Test
            @DisplayName("Проверка наличия обязательных полей")
            fun createLoanDeal_should_validate_required_fields() {

                val emptyRequest = "{}"

                mockMvc
                    .perform(post(URI).contentType(MediaType.APPLICATION_JSON).content(emptyRequest))
                    .andExpect(status().isBadRequest)
            }
        }

        @Nested
        @DisplayName("Отправка сделки на согласование")
        inner class SendLoanDealForApproval {

            val requestDto =
                SendDealForApprovalRequestDto()
                    .dealId(UUID.fromString("412e8401-e29b-41d4-a716-347645440001"))

            val responseDto =
                SendDealForApprovalResponseDto().apply {
                    message = "Договор отправлен на согласование"
                    dealId = UUID.fromString("412e8401-e29b-41d4-a716-347645440001")
                    agreementStatus =
                        SendDealForApprovalResponseDto.AgreementStatusEnum.APPROVAL_PROCESS
                }

            private val URL = "/api/v1.0/loandeal-service/loandeal/for-approval"

            @Test
            @DisplayName("Успешная отправка сделки на согласование")
            fun sendLoanDealForApproval_Success_ReturnStatusOk() {

                whenever(loanDealService.sendDealForApproval(requestDto)).thenReturn(responseDto)
                mockMvc
                    .perform(
                        patch(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto))
                    )
                    .andExpect(status().isOk)
                    .andExpect(jsonPath("$.message").value(responseDto.message))
                    .andExpect(jsonPath("$.dealId").value(responseDto.dealId.toString()))
                    .andExpect(jsonPath("$.agreementStatus").value(responseDto.agreementStatus.value))
            }

            @Test
            @DisplayName("Сделка с переданным dealId не найдена в БД")
            fun sendLoanDealForApproval_Fail_ReturnStatusNotFound() {

                requestDto.dealId = UUID.randomUUID()
                whenever(loanDealService.sendDealForApproval(requestDto))
                    .thenThrow(LoanDealNotFoundException::class.java)
                mockMvc
                    .perform(
                        patch(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto))
                    )
                    .andExpect(status().isNotFound)
            }

            @Test
            @DisplayName("В запросе не передан dealId")
            fun sendLoanDealForApproval_Fail_ReturnStatusBadRequest() {

                mockMvc
                    .perform(patch(URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isBadRequest)
            }

            @Test
            @DisplayName("Ошибка сервера")
            fun sendLoanDealForApproval_Fail_ReturnStatusInternalServerError() {
                whenever(loanDealService.sendDealForApproval(requestDto))
                    .thenThrow(RuntimeException::class.java)
                mockMvc
                    .perform(
                        patch(URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto))
                    )
                    .andExpect(status().isInternalServerError)
            }
        }

        @Nested
        @DisplayName("Согласование/одобрение сделки на этапе выдачи начальником отдела")
        inner class UpdateAgreementStatusTest {

            private val date = OffsetDateTime.now()

            private val URI = "/api/v1.0/loandeal-service/approval/"

            private val status =
                AgreementStatusUpdate().apply {
                    agreementStatus = AgreementStatusUpdate.AgreementStatusEnum.AGREED
                }

            private val responseDto =
                LoanDealUpdateStatusResponseDto().apply {
                    creditNumber = "cdc66ffa-6e2c-437c-bbe8-b429dd2c502a"
                    nameClient = "ООО Ромашка"
                    innClient = "4234567890"
                    approvedAmount = BigDecimal(10000000.00)
                    takenAmount = BigDecimal(5000000.00)
                    approvedRate = BigDecimal(15.00)
                    termTranche = 6
                    createDate = date
                    remainingAmount = BigDecimal(5000000.00)
                    agreementStatus = "AGREED"
                    message = "Операция успешно завершена"
                }

            @DisplayName("Базовый тест для успешного сценария")
            @Test
            fun `updateAgreementStatus should return 200 OK when update is successful`() {

                val dealId = UUID.randomUUID()

                Mockito.`when`(loanDealService.updateAgreementStatus(dealId, status))
                    .thenReturn(responseDto)

                mockMvc
                    .perform(
                        MockMvcRequestBuilders.patch(URI + "$dealId")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(status))
                    )
                    .andExpect(status().isOk)
                    .andExpect { result ->
                        val response = result.response.contentAsString
                        val expectedResponse = objectMapper.writeValueAsString(responseDto)
                        assertEquals(expectedResponse, response)
                    }
            }

            @DisplayName("Тест валидации тела запроса")
            @Test
            fun `updateAgreementStatus should return 400 when request body is invalid`() {
                val dealId = UUID.randomUUID()
                val invalidRequest = "{}"

                mockMvc
                    .perform(
                        MockMvcRequestBuilders.patch(URI + "$dealId")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidRequest)
                    )
                    .andExpect(status().isBadRequest)
            }

            @DisplayName("Тест обработки ошибки сервиса")
            @Test
            fun `updateAgreementStatus should return 404 when deal not found`() {
                val dealId = UUID.randomUUID()

                Mockito.`when`(loanDealService.updateAgreementStatus(dealId, status))
                    .thenThrow(EntityNotFoundException("Сделки с id $dealId не существует"))

                mockMvc
                    .perform(
                        MockMvcRequestBuilders.patch(URI + "$dealId")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(status))
                    )
                    .andExpect(status().isNotFound)
            }
        }

        @Nested
        @DisplayName("EP 6,4 Получение информации о сделках клиента")
        inner class GetLoanDealsByInnClient {

            private val url = "/api/v1.0/loandeal-service/deals"
            private val innClient = "1234567890"
            private val getLoanDealsByInnClientRequest = GetLoanDealsByInnClientRequestDto(innClient)
            private val loanDealResponseDto = GetLoanDealResponseDto()

            @Test
            @DisplayName("Успешное получение информации")
            fun returnsLoanDeal_whenRequestIsOk() {
                whenever(loanDealService.getLoanDealsByInnClient(any()))
                    .thenReturn(listOf(loanDealResponseDto))
                mockMvc
                    .perform(
                        post(url)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(getLoanDealsByInnClientRequest))
                    )
                    .andExpect(status().isOk)
                    .andExpect(
                        content().json(objectMapper.writeValueAsString(listOf(loanDealResponseDto)))
                    )
                verify(loanDealService).getLoanDealsByInnClient(any())
            }

            @DisplayName("Запрос с некорректными параметрами")
            @ParameterizedTest
            @ValueSource(
                strings =
                    [
                        "{ }",
                        "",
                        "{\"innClient\" : \"неправильный номер\" }",
                        "{\"innClient\" : \"1234567890123\" }", // более 12 цифр
                        "{\"innClient\" : \"123456789O12\" }", // 12 цифр с буквой
                        "{\"innClient\" : \"12345678901\" }", // 11 цифр
                        "{\"innClient\" : \"123456789O\" }", // 10 цифр с буквой
                        "{\"innClient\" : \"123456789\" }" // менее 10 цифр
                    ]
            )
            fun returnsBadRequest_whenBadRequest(requestBody: String) {
                mockMvc
                    .perform(post(url).contentType(MediaType.APPLICATION_JSON).content(requestBody))
                    .andExpect(status().isBadRequest)
            }

            @Test
            @DisplayName("Сделка не найдена")
            fun returnsNotFound_whenDealIsNotFound() {
                whenever(loanDealService.getLoanDealsByInnClient(any()))
                    .thenThrow(LoanDealNotFoundException("Сделка не найдена"))
                mockMvc
                    .perform(
                        post(url)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(getLoanDealsByInnClientRequest))
                    )
                    .andExpect(status().isNotFound)
                verify(loanDealService).getLoanDealsByInnClient(any())
            }
        }

        @Nested
        @DisplayName("Изменить параметры сделки")
        inner class SetLoanDealParamsById {
            private val dealId = UUID.randomUUID()
            private val curAccId = "40702810700035964668"
            private val validRate = BigDecimal.valueOf(17)
            private val validTermTranch = 12
            private val invalidTermTranch = 2
            private val URI = "/api/v1.0/loandeal-service/edit/{dealId}"

            private val validRequest =
                ChangeLoanDealRequestDto()
                    .approvedRate(validRate)
                    .termTranche(validTermTranch)
                    .curAccId(curAccId)
            private val invalidRequest =
                ChangeLoanDealRequestDto()
                    .approvedRate(validRate)
                    .termTranche(invalidTermTranch)
                    .curAccId(curAccId)
            private val successResponse =
                ChangeLoanDealResponseDto().message("Данные по сделке успешно изменены")

            @Test
            @DisplayName("Успешное изменение параметров сделки")
            fun returnsDealSuccessUpdate() {
                whenever(loanDealService.updateDealParams(dealId, validRequest))
                    .thenReturn(successResponse)

                mockMvc
                    .perform(
                        patch(URI, dealId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest))
                    )
                    .andExpect(status().isOk)
                    .andExpect(content().json(objectMapper.writeValueAsString(successResponse)))

                verify(loanDealService).updateDealParams(dealId, validRequest)
            }

            @Test
            @DisplayName("Запрос с невалидным значением term_tranche")
            fun returnsBadRequestWhenTermTrancheInvalid() {
                mockMvc
                    .perform(
                        patch(URI, dealId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalidRequest))
                    )
                    .andExpect(status().isBadRequest)
                    .andExpect(jsonPath("$.message").exists())

                verify(loanDealService, never()).updateDealParams(any(), any())
            }

            @Test
            @DisplayName("Запрос с некорректным телом запроса")
            fun returnsBadRequestWhenRequestBodyInvalid() {
                mockMvc
                    .perform(patch(URI, dealId).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isBadRequest)

                verify(loanDealService, never()).updateDealParams(any(), any())
            }

            @Test
            @DisplayName("Не найдена сделка")
            fun returnsBadRequestWhenDealNotFound() {
                whenever(loanDealService.updateDealParams(dealId, validRequest))
                    .thenThrow(LoanDealNotFoundException("Deal not found"))

                mockMvc
                    .perform(
                        patch(URI, dealId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest))
                    )
                    .andExpect(status().isNotFound)
                    .andExpect(jsonPath("$.message").exists())

                verify(loanDealService).updateDealParams(dealId, validRequest)
            }

            @Test
            @DisplayName("Ошибка обращения к базе данных")
            fun returnsInternalServerErrorWhenDatabaseErrorOccurs() {
                whenever(loanDealService.updateDealParams(dealId, validRequest))
                    .thenThrow(RuntimeException::class.java)

                mockMvc
                    .perform(
                        patch(URI, dealId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest))
                    )
                    .andExpect(status().isInternalServerError)
                    .andExpect(jsonPath("$.message").exists())

                verify(loanDealService).updateDealParams(dealId, validRequest)
            }
        }

        @Nested
        @DisplayName("EP 6.3 Изменение статуса договора")
        inner class ChangeLoanDealStatus {

            val requestDto =
                ChangeLoanDealStatusRequestDto()
                    .status(ChangeLoanDealStatusRequestDto.StatusEnum.UNDER_APPROVAL)

            val responseDto =
                ChangeLoanDealStatusResponseDto().apply {
                    status = ChangeLoanDealStatusResponseDto.StatusEnum.UNDER_APPROVAL
                    message = "Статус договора успешно изменен"
                }

            private val URL = "/api/v1.0/loandeal-service/change-status/{dealId}"

            private val dealId = UUID.fromString("412e8401-e29b-41d4-a716-347645440001")

            @Test
            @DisplayName("Успешное изменение статуса договора")
            fun changeLoanDealStatus_Success_ReturnStatusOk() {

                whenever(loanDealService.changeLoanDealStatus(dealId, requestDto))
                    .thenReturn(responseDto)
                mockMvc
                    .perform(
                        patch(URL, dealId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto))
                    )
                    .andExpect(status().isOk)
                    .andExpect(jsonPath("$.status").value(responseDto.status.value))
                    .andExpect(jsonPath("$.message").value(responseDto.message))
                verify(loanDealService).changeLoanDealStatus(any(), any())
            }

            @Test
            @DisplayName("Сделка с переданным dealId не найдена в БД")
            fun changeLoanDealStatus_Fail_ReturnStatusNotFound() {

                whenever(loanDealService.changeLoanDealStatus(dealId, requestDto))
                    .thenThrow(LoanDealNotFoundException::class.java)
                mockMvc
                    .perform(
                        patch(URL, dealId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto))
                    )
                    .andExpect(status().isNotFound)
            }

            @Test
            @DisplayName("В запросе не передано значение статуса")
            fun changeLoanDealStatus_Fail_ReturnStatusBadRequest() {

                mockMvc
                    .perform(patch(URL, dealId).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isBadRequest)
            }

            @Test
            @DisplayName("Переданный статус не соответствует сценарию изменения статусов")
            fun changeLoanDealStatus_Failed_StatusIsNotValidated() {

                whenever(loanDealService.changeLoanDealStatus(dealId, requestDto))
                    .thenThrow(LoanDealStatusValidationException::class.java)
                mockMvc
                    .perform(
                        patch(URL, dealId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto))
                    )
                    .andExpect(status().isUnprocessableEntity)
            }

            @Test
            @DisplayName("Ошибка сервера")
            fun changeLoanDealStatus_Fail_ReturnStatusInternalServerError() {

                whenever(loanDealService.changeLoanDealStatus(dealId, requestDto))
                    .thenThrow(RuntimeException::class.java)
                mockMvc
                    .perform(
                        patch(URL, dealId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto))
                    )
                    .andExpect(status().isInternalServerError)
            }
        }

        @Nested
        @DisplayName("EP 6.2.1 Автозаполнение полей по сделке на кредит")
        inner class GetLoanDealAutofill {

            private val dealId = UUID.randomUUID().toString()
            private val url = "/api/v1.0/loandeal-service/autofill"
            private val responseDto =
                LoanDealAutofillResponseDto().apply {
                    nameClient = "Test Client"
                    innClient = "1234567890"
                    ogrnClient = "0987654321"
                    formOwnership = "Общество с ограниченной ответственностью"
                    okvedClient = "62.01"
                    approvedAmount = BigDecimal(10000000)
                    remainingAmount = BigDecimal(5000000)
                    takenAmount = BigDecimal(1000000)
                    approvedTermMonths = BigDecimal(12)
                    approvedRate = BigDecimal(21.00)
                    termTranche = BigDecimal(6)
                    curAccId = "1"
                    comment = "Test comment"
                    agreement = false
                }

            @Test
            @DisplayName("Успешное получение данных автозаполнения")
            fun getLoanDealAutofill_Success_ReturnStatusOk() {
                whenever(loanDealService.getLoanDealAutofill(dealId)).thenReturn(responseDto)
                mockMvc
                    .perform(
                        get(url)
                            .param("dealId", dealId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                    )
                    .andExpect(status().isOk)
                    .andExpect(content().json(objectMapper.writeValueAsString(responseDto)))
            }

            @Test
            @DisplayName("Сделка с переданным dealId не найдена в БД")
            fun getLoanDealAutofill_Fail_ReturnStatusNotFound() {
                whenever(loanDealService.getLoanDealAutofill(dealId))
                    .thenThrow(
                        LoanDealNotFoundException("Сервер не может найти данные согласно запросу")
                    )
                mockMvc
                    .perform(
                        get(url)
                            .param("dealId", dealId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                    )
                    .andExpect(status().isNotFound)
            }

            @Test
            @DisplayName("Ошибка сервера")
            fun getLoanDealAutofill_Fail_ReturnStatusInternalServerError() {
                whenever(loanDealService.getLoanDealAutofill(dealId))
                    .thenThrow(RuntimeException("Service error"))
                mockMvc
                    .perform(
                        get(url)
                            .param("dealId", dealId.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                    )
                    .andExpect(status().isInternalServerError)
            }

            @Test
            @DisplayName("Некорректный формат UUID - должен возвращать 400")
            fun getLoanDealAutofill_InvalidUuidFormat_ReturnBadRequest() {
                mockMvc
                    .perform(
                        get(url)
                            .param("dealId", "invalid-uuid-format")
                            .contentType(MediaType.APPLICATION_JSON)
                    )
                    .andExpect(status().isBadRequest)
                    .andExpect(jsonPath("$.message").value("Некорректный запрос. Проверьте параметры"))
            }

            @Test
            @DisplayName("Частичный UUID - должен возвращать 400")
            fun getLoanDealAutofill_PartialUuid_ReturnBadRequest() {
                mockMvc
                    .perform(
                        get(url)
                            .param("dealId", "ea93a5ee-ef4a-4faa-8ef3-64f656dbd43")
                            .contentType(MediaType.APPLICATION_JSON)
                    )
                    .andExpect(status().isBadRequest)
            }

            @Test
            @DisplayName("Отсутствует параметр dealId - должен возвращать 400")
            fun getLoanDealAutofill_MissingParameter_ReturnBadRequest() {
                mockMvc
                    .perform(get(url).contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest)
            }
        }

        @Nested
        @DisplayName("EP 9.3.5 Проверка наличия активных сделок для закрытия расчетного счета")
        inner class CheckDealsExistence {

            @Test
            @DisplayName("Успешное получение ответа")
            fun checkDealsExistenceSuccess() {
                val uuid = UUID.randomUUID()
                val currAccId = uuid.toString()
                val url = "/api/v1.0/loandeal-service/${currAccId}/active-deals"
                val expected = CheckDealsExistenceResponseDto(false)
                whenever(loanDealService.checkDealsExistence(uuid)).thenReturn(expected)

                mockMvc
                    .perform(get(url))
                    .andExpect(status().isOk)
                    .andExpect(content().json(objectMapper.writeValueAsString(expected)))
            }

            @ParameterizedTest
            @DisplayName("Невалидный UUID")
            @ValueSource(
                strings =
                    [
                        "1234567890",
                        "ea93a5ee_ef4a_4faa_8ef3_64f656dbd43",
                        "ea93a5ee-ef4a-4faa-8ef3-64f656dbd4321"
                    ]
            )
            fun checkDealsExistenceFail(currAccId: String) {
                val url = "/api/v1.0/loandeal-service/${currAccId}/active-deals"
                mockMvc.perform(get(url)).andExpect(status().isBadRequest)
            }
        }

        @Nested
        @DisplayName("EP 6.8.1 Получение данных по сделке")
        inner class GetLoanDealInfo {

            private val dealId = UUID.randomUUID()

            private val url = "/api/v1.0/loandeal-service/"

            private val documentTemplates: List<String> =
                listOf(
                    "Банк EVERGREEN, именуемый в дальнейшем «Банк»...",
                    "Содержимое вторго шаблона...",
                    "Содержимое третьего шаблона..."
                )

            private val validResponseDto =
                GetLoanDealInfoResponseDto()
                    .content(documentTemplates)
                    .createDate(OffsetDateTime.now())
                    .creditNumber("EVG-0101-0001-001")
                    .termTranche(12)
                    .limitId(UUID.randomUUID())
                    .curAccountId(UUID.randomUUID())
                    .managerId(UUID.randomUUID())
                    .subRequestId("111580011_1")
                    .curAccId("40702810700035964668")

            @Test
            @DisplayName("Успешное получение данных по сделке - 200 Ok")
            fun getLoanDealInfo_200_ok() {
                whenever(loanDealService.getLoanDealInfo(dealId)).thenReturn(validResponseDto)

                mockMvc
                    .perform(get("${url}/${dealId}").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk)
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect { result ->
                        val response = result.response.contentAsString
                        val expectedResponse = objectMapper.writeValueAsString(validResponseDto)
                        assertEquals(expectedResponse, response)
                    }

                verify(loanDealService).getLoanDealInfo(dealId)
            }

            @ParameterizedTest
            @ValueSource(
                strings =
                    [" ", "Invalid-UUID", "1234567890", "wrong401-e29b-41d4-a716-34764544UUID", "null"]
            )
            @DisplayName("Невалидные path параметры dealId - 400 Bad Request")
            fun getLoanDealInfo_400_BadRequest(dealId: String) {
                mockMvc
                    .perform(get("${url}/${dealId}").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest)

                verify(loanDealService, never()).getLoanDealInfo(any())
            }

            @Test
            @DisplayName("Данные по сделке не найдены - 404 NotFound")
            fun getLoanDealInfo_404_NotFound() {
                doThrow(LoanDealNotFoundException::class.java)
                    .`when`(loanDealService)
                    .getLoanDealInfo(any())

                mockMvc
                    .perform(get("${url}/${dealId}").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound)

                verify(loanDealService).getLoanDealInfo(any())
            }

            @Test
            @DisplayName("Внутренняя ошибка сервера - 500 InternalServerError")
            fun getLoanDealInfo_500_InternalServerError() {
                doThrow(RuntimeException::class.java).`when`(loanDealService).getLoanDealInfo(any())

                mockMvc
                    .perform(get("${url}/${dealId}").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isInternalServerError)

                verify(loanDealService).getLoanDealInfo(any())
            }
        }
    }
}
