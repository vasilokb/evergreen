package aston.lab.loandealserver.controller

import aston.lab.loandealserver.dto.PayOrderResponseDto
import aston.lab.loandealserver.exception.LoanDealNotFoundException
import java.util.UUID
import kotlin.test.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

class PayOrderControllerTest : AbstractMvcTest() {

    @Nested
    @DisplayName("Автозаполнение полей платежного ордера")
    inner class GetPayOrderByLoanDealIdTest {

        val payOrderResponseDto =
            PayOrderResponseDto()
                .bankName("ПАО EverGreen")
                .bik("044525225")
                .kpp("773601001")
                .purpose("Пополнение оборотных средств")
                .takenAmount(5000000.0)
                .curAccId("12345678901234567890")
                .nameClient("ООО Ромашка")
                .innClient("1234567890")
                .ogrnClient("1234567890123")
                .formOwnership("Общество с ограниченной ответственностью")
                .okvedClient("62.01")

        private val URI = "/api/v1.0/loandeal-service/auto-transfer-cash/autofill"

        @Test
        fun getPayOrderByLoanId_should_return_200_OK_when_id_exist() {
            whenever(payOrderService.getPayOrderByLoanDealId(any<UUID>()))
                .thenReturn(payOrderResponseDto)

            mockMvc
                .perform(
                    get(URI)
                        .queryParam("dealId", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk)
                .andExpect { result ->
                    val response = result.response.contentAsString
                    val expectedResponse = objectMapper.writeValueAsString(payOrderResponseDto)

                    assertEquals(expectedResponse, response)
                }
        }

        @Test
        fun getPayOrderByLoanId_should_return_400_BAD_REQUEST_when_request_is_invalid() {
            whenever(payOrderService.getPayOrderByLoanDealId(any<UUID>()))
                .thenThrow(MethodArgumentTypeMismatchException::class.java)

            mockMvc
                .perform(
                    get(URI)
                        .queryParam("dealId", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isBadRequest)
        }

        @Test
        fun getPayOrderByLoanId_should_return_404_NOT_FOUND_when_id_not_exist() {
            whenever(payOrderService.getPayOrderByLoanDealId(any<UUID>()))
                .thenThrow(LoanDealNotFoundException::class.java)

            mockMvc
                .perform(
                    get(URI)
                        .queryParam("dealId", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound)
        }

        @Test
        fun getPayOrderByLoanId_should_return_500_INTERNAL_SERVER_ERROR_when_service_thrown_exception() {
            whenever(payOrderService.getPayOrderByLoanDealId(any<UUID>()))
                .thenThrow(RuntimeException::class.java)

            mockMvc
                .perform(
                    get(URI)
                        .queryParam("dealId", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isInternalServerError)
        }
    }
}
