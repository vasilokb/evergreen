package controller

import aston.lab.bkiserver.controller.CreditRatingEndpoint
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRating
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRatingResponse
import aston.lab.bkiserver.service.CreditRatingService
import com.mongodb.assertions.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(MockitoExtension::class)
class CreditRatingEndpointTest {

    private lateinit var creditRatingService: CreditRatingService
    private lateinit var endpoint: CreditRatingEndpoint

    @BeforeEach
    fun setUp() {
        creditRatingService = mock()
        endpoint = CreditRatingEndpoint(creditRatingService)
    }

    @Test
    fun `getCreditRating should delegate to service and return response`() {

        val request = CalcCreditRating().apply {
            inn = "1234567890"
            ogrn = "1234567890123"
            organizationName = "Test Organization"
        }
        val expectedResponse = CalcCreditRatingResponse().apply {
            clientID = "1234567890"

        }

        whenever(creditRatingService.calcCreditRating(request)).thenReturn(expectedResponse)

        val response = endpoint.getCreditRating(request)

        assertNotNull(response)
        assertEquals(expectedResponse, response)
        assertEquals("1234567890", response.clientID)

        verify(creditRatingService).calcCreditRating(request)
    }

    @Test
    fun `getCreditRating should handle client not found scenario`() {

        val request = CalcCreditRating().apply {
            inn = "non-existent-inn"
            ogrn = "non-existent-ogrn"
            organizationName = "Non Existent Org"
        }
        val expectedResponse = CalcCreditRatingResponse().apply {
            clientID = "Клиента с такими параметрами не найден"
        }

        whenever(creditRatingService.calcCreditRating(request)).thenReturn(expectedResponse)

        val response = endpoint.getCreditRating(request)

        assertNotNull(response)
        assertEquals("Клиента с такими параметрами не найден", response.clientID)

        verify(creditRatingService).calcCreditRating(request)
    }

    @Test
    fun `getCreditRating should pass through service response without modification`() {

        val request = CalcCreditRating().apply {
            inn = "test-inn"
            ogrn = "test-ogrn"
            organizationName = "Test Org"
        }
        val serviceResponse = CalcCreditRatingResponse().apply {
            clientID = "test-client-id"

        }

        whenever(creditRatingService.calcCreditRating(request)).thenReturn(serviceResponse)


        val response = endpoint.getCreditRating(request)

        assertSame(serviceResponse, response)
        assertEquals("test-client-id", response.clientID)

        verify(creditRatingService).calcCreditRating(request)
    }

    @Test
    fun `getCreditRating should work with minimal request data`() {

        val request = CalcCreditRating().apply {
            inn = "minimal-inn"

        }
        val expectedResponse = CalcCreditRatingResponse().apply {
            clientID = "minimal-inn"
        }

        whenever(creditRatingService.calcCreditRating(request)).thenReturn(expectedResponse)

        val response = endpoint.getCreditRating(request)

        assertNotNull(response)
        assertEquals("minimal-inn", response.clientID)

        verify(creditRatingService).calcCreditRating(request)
    }

}
