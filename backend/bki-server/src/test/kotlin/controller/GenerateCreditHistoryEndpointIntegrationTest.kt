package controller

import aston.lab.bkiserver.controller.GenerateCreditHistoryEndpoint
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistory
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse
import aston.lab.bkiserver.service.GenerateCreditHistoryService
import com.mongodb.assertions.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.math.BigInteger

class GenerateCreditHistoryEndpointIntegrationTest {

    private lateinit var generateCreditHistoryService: GenerateCreditHistoryService
    private lateinit var endpoint: GenerateCreditHistoryEndpoint

    @BeforeEach
    fun setUp() {
        generateCreditHistoryService = mock()
        endpoint = GenerateCreditHistoryEndpoint(generateCreditHistoryService)
    }

    @Test
    fun `should delegate request to service`() {

        val request = GenerateCreditHistory().apply {
            inn = "1234567890"
            businessType = "Малый бизнес"
            organizationName = "Test Organization"
        }

        val expectedResponse = GenerateCreditHistoryResponse().apply {
            client = GenerateCreditHistoryResponse.Client().apply {
                organizationName = "Test Organization"
                inn = "1234567890"
            }
        }

        whenever(generateCreditHistoryService.generateCreditHistory(request)).thenReturn(expectedResponse)

        val response = endpoint.generateCreditHistory(request)

        assertNotNull(response)
        assertEquals("Test Organization", response.client.organizationName)
        assertEquals("1234567890", response.client.inn)
        verify(generateCreditHistoryService).generateCreditHistory(request)
    }

    @Test
    fun `should handle new client generation scenario`() {

        val request = GenerateCreditHistory().apply {
            inn = "new-client-inn"
            businessType = "Средний бизнес"
            organizationName = "New Client Organization"
        }

        val expectedResponse = GenerateCreditHistoryResponse().apply {
            client = GenerateCreditHistoryResponse.Client().apply {
                organizationName = "New Client Organization"
                inn = "new-client-inn"
            }
            activeCredits = GenerateCreditHistoryResponse.ActiveCredits().apply {
                credit.add(GenerateCreditHistoryResponse.ActiveCredits.Credit().apply {
                    totalAmount = BigInteger.valueOf(1000000)
                })
            }
        }

        whenever(generateCreditHistoryService.generateCreditHistory(request)).thenReturn(expectedResponse)

        val response = endpoint.generateCreditHistory(request)

        assertNotNull(response)
        assertEquals("New Client Organization", response.client.organizationName)
        assertEquals("new-client-inn", response.client.inn)
        assertNotNull(response.activeCredits)
        assertEquals(1, response.activeCredits!!.credit.size)
        verify(generateCreditHistoryService).generateCreditHistory(request)
    }

}