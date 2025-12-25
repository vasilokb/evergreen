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
import org.mockito.Mockito.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class CreditRatingEndpointIntegrationTest {

    private lateinit var creditRatingService: CreditRatingService
    private lateinit var creditRatingEndpoint: CreditRatingEndpoint

    @BeforeEach
    fun setUp() {
        creditRatingService = mock()
        creditRatingEndpoint = CreditRatingEndpoint(creditRatingService)
    }

    @Test
    fun `should delegate request to service`() {

        val request = CalcCreditRating().apply {
            inn = "1234567890"
            ogrn = "1234567890123"
            organizationName = "Test Organization"
        }

        val expectedResponse = CalcCreditRatingResponse().apply {
            clientID = "1234567890"
        }

        whenever(creditRatingService.calcCreditRating(request)).thenReturn(expectedResponse)


        val response = creditRatingEndpoint.getCreditRating(request)


        assertNotNull(response)
        assertEquals("1234567890", response.clientID)
        verify(creditRatingService).calcCreditRating(request)
    }

    @Test
    fun `should handle client not found scenario`() {

        val request = CalcCreditRating().apply {
            inn = "non-existent-inn"
            ogrn = "non-existent-ogrn"
            organizationName = "Non Existent Org"
        }

        val expectedResponse = CalcCreditRatingResponse().apply {
            clientID = "Клиента с такими параметрами не найден"
        }

        whenever(creditRatingService.calcCreditRating(request)).thenReturn(expectedResponse)


        val response = creditRatingEndpoint.getCreditRating(request)


        assertNotNull(response)
        assertEquals("Клиента с такими параметрами не найден", response.clientID)
        verify(creditRatingService).calcCreditRating(request)
    }

    @Test
    fun `should work with minimal request data`() {

        val request = CalcCreditRating().apply {
            inn = "minimal-inn"
        }

        val expectedResponse = CalcCreditRatingResponse().apply {
            clientID = "minimal-inn"
        }

        whenever(creditRatingService.calcCreditRating(request)).thenReturn(expectedResponse)

        val response = creditRatingEndpoint.getCreditRating(request)

        assertNotNull(response)
        assertEquals("minimal-inn", response.clientID)
        verify(creditRatingService).calcCreditRating(request)
    }

    @Test
    fun `should pass through service response without modification`() {

        val request = CalcCreditRating().apply {
            inn = "test-inn"
            ogrn = "test-ogrn"
            organizationName = "Test Org"
        }

        val serviceResponse = CalcCreditRatingResponse().apply {
            clientID = "test-client-id"
        }

        whenever(creditRatingService.calcCreditRating(request)).thenReturn(serviceResponse)


        val response = creditRatingEndpoint.getCreditRating(request)

      
        assertSame(serviceResponse, response)
        assertEquals("test-client-id", response.clientID)
        verify(creditRatingService).calcCreditRating(request)
    }

}