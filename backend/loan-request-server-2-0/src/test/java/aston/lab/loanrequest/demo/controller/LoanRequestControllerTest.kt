package aston.lab.loanrequest.demo.controller

import aston.lab.loanrequest.demo.exception.LoanRequestStatusChangeException
import aston.lab.loanrequest.demo.exception.RequestNotFoundException
import aston.lab.loanrequest.dto.ChangeLoanRequestStatusResponseDto
import aston.lab.loanrequest.dto.ChangeStatusesRequestDto
import aston.lab.loanrequest.demo.exception.FilteredDataNotFoundException
import aston.lab.loanrequest.demo.util.DictionaryUtil
import aston.lab.loanrequest.dto.ChangeStatusItemDto
import aston.lab.loanrequest.dto.ChangeStatusRequestDto
import aston.lab.loanrequest.dto.LoanRequestDto
import aston.lab.loanrequest.dto.MessageResponseDto
import aston.lab.loanrequest.dto.EditRequestDto
import aston.lab.loanrequest.dto.UpdatedLoanRequestResponseDto
import aston.lab.loanrequest.dto.EditResponseDto
import aston.lab.loanrequest.dto.PaginationLoanRequestResponseDto
import feign.FeignException.InternalServerError
import jakarta.persistence.EntityNotFoundException
import java.util.UUID
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.Mockito
import org.mockito.Mockito.doThrow
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.kotlin.whenever
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.ObjectNode
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.MethodSource
import java.math.BigDecimal
import java.util.stream.Stream
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders

class LoanRequestControllerTest : AbstractMvcTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Nested
    @DisplayName("Тесты для метода createLoanRequest")
    inner class CreateLoanRequest {
        private val validLoanRequest: LoanRequestDto = LoanRequestDto(
            clientId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000"),
            nameClient = "ООО ИТехнологии",
            formOwnership = "Общество с ограниченной ответственностью",
            innClient = "1234567890",
            ogrnClient = "1234567890123",
            okvedClient = "62.01",
            termMonths = 12,
            amount = 100000,
            purpose = "WORKING_CAPITAL",
            pledge = "GUARANTEE_OF_FOUNDERS",
            comment = "Дополнительные условия",
            managerId = UUID.fromString("550e8400-e29b-41d4-a716-446655440001"))

        private val url = "/api/v1.0/loanrequest-service/loanrequest"

        @Test
        @DisplayName("Успешно создание заявки - 201 CREATED")
        fun testCreateLoanRequest_201() {
            Mockito.`when`(loanRequestService.createLoanRequest(validLoanRequest)).thenReturn(
                MessageResponseDto("Заявка успешно создана")
            )
            mvc.perform(
                post(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validLoanRequest))
            )
                .andExpect(status().isCreated)
                .andExpect(jsonPath("$.message").value("Заявка успешно создана"))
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
            ]
        )
        @DisplayName("Невалидные значения - 400 Bad Request")
        fun testCreateLoanRequest_400(jsonRequest: String) {
//
            mvc.perform(
                post(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonRequest)
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("Невалидная цель, залог или форма собвственности  - 400 Bad Request")
        fun testCreateLoanRequest_400_invalidPurpose() {
            Mockito.`when`(loanRequestService.createLoanRequest(validLoanRequest))
                .thenThrow(IllegalArgumentException::class.java)
            mvc.perform(
                post(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validLoanRequest))
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("Ошибка сервера - 500 Internal Server Error")
        fun testCreateLoanRequest_500() {
            Mockito.`when`(loanRequestService.createLoanRequest(validLoanRequest))
                .thenThrow(InternalServerError::class.java)
            mvc.perform(
                post(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validLoanRequest))
            )
                .andExpect(status().isInternalServerError)
        }
    }

    @Nested
    @DisplayName("Тесты для метода changeLoanRequestStatuses")
    inner class ChangeLoanRequestStatuses {
        private val url = "/api/v1.0/loanrequest-service/change-statuses"

        private val validChangeStatusesRequestDto: ChangeStatusesRequestDto = ChangeStatusesRequestDto(
            loanRequestId = listOf(UUID.randomUUID(), UUID.randomUUID()),
            statusId = 4
        )

        @Test
        @DisplayName("Успешное изменение статуса полученных заявок - 200 Ok")
        fun testChangeLoanRequestStatuses_200_ok() {
            Mockito.doNothing().`when`(loanRequestService).changeLoanRequestStatuses(any())
            mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validChangeStatusesRequestDto))
            )
                .andExpect(status().isOk)
            verify(loanRequestService).changeLoanRequestStatuses(any())
        }

        @ParameterizedTest
        @ValueSource(
            strings = [
                """{
                    "loanRequestId": ["Invalid-UUID"],
                    "statusId": "4"
                    }""",

                """{
                    "loanRequestId": ["85ac165c-ff55-492f-9a60-a66a1f8666a2"],
                    "statusId": null
                    }""",

                """{
                    "statusId": "4"
                    }""",

                """{
                    "loanRequestId": ["a022d9c1-03b4-489e-9d80-8531c597eacf"],
                    }""",
            ]
        )
        @DisplayName("Невалидные и отсутствующие обязательные параметры - 400 Bad Request")
        fun testChangeLoanRequestStatuses_400_BadRequest(jsonRequest: String) {
            mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonRequest)
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("Одна или несколько заявок не найдены - 404 Not Found")
        fun testChangeLoanRequestStatuses_404_NotFound() {
            doThrow(EntityNotFoundException::class.java).`when`(loanRequestService).changeLoanRequestStatuses(any())
            mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validChangeStatusesRequestDto))
            )
                .andExpect(status().isNotFound)
            verify(loanRequestService).changeLoanRequestStatuses(any())
        }

        @Test
        @DisplayName("Запрос с ошибкой сервера - 500 Internal Server Error")
        fun testChangeLoanRequestStatuses_500_InternalServerError() {
            doThrow(InternalServerError::class.java).`when`(loanRequestService).changeLoanRequestStatuses(any())
            mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validChangeStatusesRequestDto))
            )
                .andExpect(status().isInternalServerError)
            verify(loanRequestService).changeLoanRequestStatuses(any())
        }

    }

    @Nested
    @DisplayName("EP 4.10, Тесты для метода changeRequestStatusToDeleted")
    inner class ChangeRequestStatusToDeleted {

            private val URL = "/api/v1.0/loanrequest-service/{request_id}"
            private val REQUEST_ID = UUID.randomUUID()
            private val RESPONSE_DTO = ChangeLoanRequestStatusResponseDto("Статус заявки успешно изменен")


        @Test
        @DisplayName("Успешное изменение статуса на DELETED для существующей заявки")
        fun shouldReturnOk_whenValidRequest() {
            whenever(loanRequestService.changeRequestStatusToDeleted(REQUEST_ID)).thenReturn(RESPONSE_DTO)

            mvc.perform(patch(URL, REQUEST_ID))
                .andExpect(status().isOk)
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Статус заявки успешно изменен"))
        }

        @Test
        @DisplayName("Ошибка 400 при попытке изменить заявку не в статусе DRAFT")
        fun shouldReturnBadRequest_whenRequestNotInDraftStatus() {
            whenever(loanRequestService.changeRequestStatusToDeleted(REQUEST_ID))
                .thenThrow(LoanRequestStatusChangeException("Некорректный запрос, заявка не находится в статусе 'Черновик'"))

            mvc.perform(patch(URL, REQUEST_ID))
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("Ошибка 400 при невалидном UUID в запросе")
        fun shouldReturnBadRequest_whenInvalidUUID() {
            mvc.perform(patch(URL, "invalid-uuid"))
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("Ошибка 404 при попытке изменить несуществующую заявку")
        fun shouldReturnNotFound_whenRequestNotFound() {
            whenever(loanRequestService.changeRequestStatusToDeleted(REQUEST_ID))
                .thenThrow(RequestNotFoundException(""))

            mvc.perform(patch(URL, REQUEST_ID))
                .andExpect(status().isNotFound)
        }

        @Test
        @DisplayName("Ошибка 500 при внутренней ошибке сервера")
        fun shouldReturnInternalError_whenServerError() {
            whenever(loanRequestService.changeRequestStatusToDeleted(REQUEST_ID))
                .thenThrow(RuntimeException("Internal error"))

            mvc.perform(patch(URL, REQUEST_ID))
                .andExpect(status().isInternalServerError)
        }
    }

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    @Nested
    @DisplayName("Тесты для метода editLoanRequest")
    inner class EditLoanRequest {

        private val requestId = UUID.randomUUID()
        private val urlEdit = "/api/v1.0/loanrequest-service/edit/{requestId}"

        private val editResponseDto = EditResponseDto(
            message = "Loan request updated successfully.",
            updatedData = UpdatedLoanRequestResponseDto(
                requestId = requestId,
                amount = BigDecimal.ZERO,
                termMonths = 0,
                purpose = "",
                pledge = ""
            )
        )

        private val validFullRequest = EditRequestDto(
            amount = BigDecimal.valueOf(10000000),
            termMonths = 24,
            purposeId = 2,
            pledgeId = 3,
            comment = "comment"
        )

        @ParameterizedTest
        @CsvSource(
            "10000000, 1, 2, 24, 'comment'",
            "10000000, 1, 2, 24, ''"
        )
        @DisplayName("Успешное изменение(200-OK)")
        fun testEditLoanRequestOk(
            amount: BigDecimal,
            pledgeId: Int,
            purposeId: Int,
            termMonths: Int,
            comment: String,
        ) {
            val editRequest = EditRequestDto(
                amount = amount,
                termMonths = termMonths,
                purposeId = purposeId,
                pledgeId = pledgeId,
                comment = if (comment.isNotEmpty()) comment else null
            )

            whenever(loanRequestService.editLoanRequest(requestId, editRequest)).thenReturn(editResponseDto)

            mockMvc.perform(put(urlEdit, requestId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(editRequest)))
                .andExpect(status().isOk)
                .andExpect(content().json(objectMapper.writeValueAsString(editResponseDto)))

            verify(loanRequestService).editLoanRequest(requestId, editRequest)
        }

        @ParameterizedTest
        @MethodSource("missingRequiredField")
        @DisplayName("Запрос без обязательного параметра (400-BadRequest)")
        fun testEditLoanRequestWithoutRequiredField(
            amount: BigDecimal?,
            pledge: String?,
            purpose: String?,
            termMonths: Int?
        ) {
            val jsonNode: ObjectNode = objectMapper.createObjectNode()
            amount?.let { jsonNode.put("amount", it) }
            pledge?.let { jsonNode.put("pledge", it) }
            purpose?.let { jsonNode.put("purpose", it) }
            termMonths?.let { jsonNode.put("termMonths", it) }
            jsonNode.put("comment", "Общий комментарий")

            mockMvc.perform(put(urlEdit, requestId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonNode.toString()))
                .andExpect(status().isBadRequest)

            verifyNoInteractions(loanRequestService)
        }

        private fun missingRequiredField(): Stream<Arguments> {
            return Stream.of(
                Arguments.of(null, "Поручительство учредителей", "Рефинансирование", 24),
                Arguments.of(BigDecimal.valueOf(10000000), null, "Рефинансирование", 24),
                Arguments.of(BigDecimal.valueOf(10000000), "Поручительство учредителей", null, 24),
                Arguments.of(BigDecimal.valueOf(10000000), "Поручительство учредителей", "Рефинансирование", null))
        }

        @Test
        @DisplayName("Запрос с NotFound(404-NotFound)")
        fun testEditLoanRequestWithNotFoundError() {
            doThrow(RequestNotFoundException::class.java).whenever(loanRequestService)
                .editLoanRequest(requestId, validFullRequest)

            mockMvc.perform(put(urlEdit, requestId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validFullRequest)))
                .andExpect(status().isNotFound)

            verify(loanRequestService).editLoanRequest(requestId, validFullRequest)
        }

        @Test
        @DisplayName("Ошибка на стороне сервера (500-InternalServerError)")
        fun testEditLoanRequestWithInternalServerError() {
            doThrow(RuntimeException::class.java).whenever(loanRequestService)
                .editLoanRequest(requestId, validFullRequest)

            mockMvc.perform(put(urlEdit, requestId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validFullRequest)))
                .andExpect(status().isInternalServerError)

            verify(loanRequestService).editLoanRequest(requestId, validFullRequest)
        }

    }

    @Nested
    @DisplayName("Тесты для метода getInformationPaginationLoanRequest")
    inner class GetLoanRequestWithPaginationAndFilterTest {

        private val uri = "/api/v1.0/loanrequest-service/loanrequest"

        private val responseDto = PaginationLoanRequestResponseDto(
            totalItems = 10,
            totalPages = 2,
            page = 1,
            pageSize = 20,
            data = emptyList()
        )


        @ParameterizedTest
        @ValueSource(
            strings = ["?mainRequestId=111000001000" +
                    "&nameClient=ООО 'ИТехнологии'" +
                    "&innClient=1234567890" +
                    "&amount=50000000.00" +
                    "&termMonths=24" +
                    "&purposeId=1" +
                    "&statusId=1" +
                    "&createDateFrom=2004-10-19" +
                    "&createDateTo=2004-11-19" +
                    "&page=1" +
                    "&pageSize=20",

                "?mainRequestId=111000001000" +
                        "&nameClient=ООО 'ИТехнологии'" +
                        "&innClient=1234567890"
            ]
        )
        @DisplayName("Успешный запрос со всеми параметрами")
        fun paginationLoanRequestResponseDto_withResponse_200_when_paramIsValid(params: String) {

            whenever(loanRequestService.getLoanDealsWithFilterAndPagination(any()))
                .thenReturn(responseDto)

            mvc.get(uri + params) {
                accept = MediaType.APPLICATION_JSON
            }.andExpect {
                status { is2xxSuccessful() }
                content { json(mapper.writeValueAsString(responseDto)) }
            }
        }

        @ParameterizedTest
        @ValueSource(strings = ["?innClient=366406931a", "?innClient=366406", "?pageSize=25",
            "?innClient=3664069 15", "?page=0"])
        @DisplayName("Проверка невалидный параметров")
        fun paginationLoanRequestResponseDto_when_inn_not_valid(param: String) {

            mvc.perform(MockMvcRequestBuilders.get(uri + param))
                .andExpect(status().is4xxClientError)
        }

        @Test
        @DisplayName("Ошибка 204 валидации параметров для статуса")
        fun getLoanDealsWithFilterAndPagination_when_string_enum_not_valid() {
            whenever(loanRequestService.getLoanDealsWithFilterAndPagination(any()))
                .thenThrow(FilteredDataNotFoundException("Нет данных, соответствующих запросу"))

            val partParams = "?status=${(100..110).random()}"
            mvc.perform(MockMvcRequestBuilders.get(uri + partParams))
                .andExpect(status().isNoContent)

        }
    }

    @Nested
    @DisplayName("Тесты для метода changeRequestsStatus")
    inner class ChangeRequestsStatus {
        private val url = "/api/v1.0/loanrequest-service/change-status"
        private val requestId = UUID.randomUUID()
        private val status = DictionaryUtil.statusEntities[1]
        private val validChangeStatusRequestDto = ChangeStatusRequestDto(
            listOf(
                ChangeStatusItemDto(requestId, status.id)
            )
        )

        @Test
        @DisplayName("Успешное изменение статуса полученных заявок - 200 Ok")
        fun testChangeRequestsStatus_200_ok() {
            Mockito.`when`(loanRequestService.changeRequestsStatus(validChangeStatusRequestDto)).thenReturn(
                MessageResponseDto("Статус заявки успешно изменен")
            )

            mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validChangeStatusRequestDto))
            )
                .andExpect(status().isOk)
                .andExpect(jsonPath("$.message").value("Статус заявки успешно изменен"))

            verify(loanRequestService).changeRequestsStatus(any())
        }

        @ParameterizedTest
        @ValueSource(
            strings = [
                """{
                    "requests": [
                        {
                            "requestId": "Invalid-UUID",
                            "statusId": 2
                        }
                    ]
                }""",

                """{
                    "requests": [
                        {
                            "requestId": "a022d9c1-03b4-489e-9d80-8531c597eacf",
                            "statusId": -1
                        }
                    ]
                }""",

                """{
                    "requests": [
                        {
                            "requestId": "a022d9c1-03b4-489e-9d80-8531c597eacf",
                            "statusId": null
                        }
                    ]
                }""",

                """{
                    "requests": [
                        {
                            "statusId": 4
                        }
                    ]
                }""",

                """{
                    "requests": [
                        {
                            "requestId": "a022d9c1-03b4-489e-9d80-8531c597eacf"
                        }
                    ]
                }""",
            ]
        )
        @DisplayName("Невалидные и отсутствующие обязательные параметры - 400 Bad Request")
        fun testChangeRequestsStatus_400_BadRequest(jsonRequest: String) {
            mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(jsonRequest)
            )
                .andExpect(status().isBadRequest)
        }

        @Test
        @DisplayName("Одна или несколько заявок не найдены - 404 Not Found")
        fun testChangeRequestsStatus_404_NotFound() {
            doThrow(EntityNotFoundException::class.java).`when`(loanRequestService).changeRequestsStatus(any())

            mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validChangeStatusRequestDto))
            )
                .andExpect(status().isNotFound)

            verify(loanRequestService).changeRequestsStatus(any())
        }

        @Test
        @DisplayName("Внутренняя ошибка сервера - 500 Internal Server Error")
        fun testChangeRequestsStatus_500_InternalServerError() {
            doThrow(RuntimeException::class.java).`when`(loanRequestService).changeRequestsStatus(any())

            mvc.perform(
                patch(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(validChangeStatusRequestDto))
            )
                .andExpect(status().isInternalServerError)

            verify(loanRequestService).changeRequestsStatus(any())
        }
    }

}
