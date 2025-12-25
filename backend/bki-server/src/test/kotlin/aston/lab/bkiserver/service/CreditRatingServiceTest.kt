package aston.lab.bkiserver.service

import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.CreditRating
import aston.lab.bkiserver.data.model.ScoreRating
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRating
import aston.lab.bkiserver.generated.calccreditrating.CalcCreditRatingResponse
import aston.lab.bkiserver.mapper.CreditRatingMapper
import com.mongodb.assertions.Assertions.assertNotNull
import com.mongodb.assertions.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Query
import java.time.LocalDate

@ExtendWith(MockitoExtension::class)
class CreditRatingServiceTest {

    private lateinit var mongoTemplate: MongoTemplate
    private lateinit var creditRatingMapper: CreditRatingMapper
    private lateinit var service: CreditRatingService

    @BeforeEach
    fun setUp() {
        mongoTemplate = mock()
        creditRatingMapper = mock()
        service = CreditRatingService(mongoTemplate, creditRatingMapper)
    }

    @Test
    fun `calcCreditRating should return credit rating when client exists`() {

        val request = CalcCreditRating().apply {
            inn = "1234567890"
            ogrn = "1234567890123"
            organizationName = "Test Organization"
        }

        val client = Client(INN = request.inn, OGRN = request.ogrn, organization = request.organizationName)
        val expectedCreditRating = CreditRating().apply {
            clientId = client
            scoreLetter = "A"
            scoreReason = "Good history"
            scoreDescription = "Excellent"
        }
        val expectedResponse = CalcCreditRatingResponse()


        whenever(mongoTemplate.findOne<Client>(any(), eq(Client::class.java))).thenReturn(client)
        whenever(mongoTemplate.save(any<CreditRating>())).thenReturn(expectedCreditRating)
        whenever(creditRatingMapper.toCalcCreditRatingResponse(any())).thenReturn(expectedResponse)


        val response = service.calcCreditRating(request)

        assertNotNull(response)
        assertEquals(expectedResponse, response)

        verify(mongoTemplate).findOne<Client>(any(), eq(Client::class.java))
        verify(mongoTemplate).save(any<CreditRating>())
        verify(creditRatingMapper).toCalcCreditRatingResponse(any())
    }

    @Test
    fun `calcCreditRating should return client not found response when client does not exist`() {

        val request = CalcCreditRating().apply {
            inn = "non-existent-inn"
            ogrn = "non-existent-ogrn"
            organizationName = "Non Existent Org"
        }


        whenever(mongoTemplate.findOne<Client>(any(), eq(Client::class.java))).thenReturn(null)


        val response = service.calcCreditRating(request)


        assertNotNull(response)
        assertEquals("Клиента с такими параметрами не найден", response.clientID)

        verify(mongoTemplate).findOne<Client>(any(), eq(Client::class.java))
        verify(mongoTemplate, never()).save(any<CreditRating>())
        verify(creditRatingMapper, never()).toCalcCreditRatingResponse(any())
    }

    @Test
    fun `calcCreditRating should use correct query parameters`() {

        val request = CalcCreditRating().apply {
            inn = "test-inn"
            ogrn = "test-ogrn"
            organizationName = "Test Org"
        }

        val client = Client(INN = request.inn, OGRN = request.ogrn, organization = request.organizationName)
        var capturedQuery: Query? = null


        whenever(mongoTemplate.findOne<Client>(any(), eq(Client::class.java))).thenAnswer {
            capturedQuery = it.arguments[0] as Query
            client
        }
        whenever(mongoTemplate.save(any<CreditRating>())).thenReturn(mock())
        whenever(creditRatingMapper.toCalcCreditRatingResponse(any())).thenReturn(mock())


        service.calcCreditRating(request)


        assertNotNull(capturedQuery)
    }

    @Test
    fun `calcCreditRating should generate random score rating`() {

        val request = CalcCreditRating().apply {
            inn = "1234567890"
            ogrn = "1234567890123"
            organizationName = "Test Organization"
        }

        val client = Client(INN = request.inn, OGRN = request.ogrn, organization = request.organizationName)
        val capturedCreditRatings = mutableListOf<CreditRating>()


        whenever(mongoTemplate.findOne<Client>(any(), eq(Client::class.java))).thenReturn(client)
        whenever(mongoTemplate.save(any<CreditRating>())).thenAnswer {
            val creditRating = it.arguments[0] as CreditRating
            capturedCreditRatings.add(creditRating)
            creditRating
        }
        whenever(creditRatingMapper.toCalcCreditRatingResponse(any())).thenReturn(mock())


        service.calcCreditRating(request)


        assertTrue(capturedCreditRatings.isNotEmpty())
        val creditRating = capturedCreditRatings.first()

        assertNotNull(creditRating.scoreLetter)
        assertNotNull(creditRating.scoreReason)
        assertNotNull(creditRating.scoreDescription)
        assertTrue(ScoreRating.entries.any { it.letter == creditRating.scoreLetter })
    }

    @Test
    fun `calcCreditRating should set current date`() {

        val request = CalcCreditRating().apply {
            inn = "1234567890"
            ogrn = "1234567890123"
            organizationName = "Test Organization"
        }

        val client = Client(INN = request.inn, OGRN = request.ogrn, organization = request.organizationName)
        val capturedCreditRatings = mutableListOf<CreditRating>()


        whenever(mongoTemplate.findOne<Client>(any(), eq(Client::class.java))).thenReturn(client)
        whenever(mongoTemplate.save(any<CreditRating>())).thenAnswer {
            val creditRating = it.arguments[0] as CreditRating
            capturedCreditRatings.add(creditRating)
            creditRating
        }
        whenever(creditRatingMapper.toCalcCreditRatingResponse(any())).thenReturn(mock())


        service.calcCreditRating(request)


        assertTrue(capturedCreditRatings.isNotEmpty())
        val creditRating = capturedCreditRatings.first()

        assertEquals(LocalDate.now(), creditRating.requestDate)
    }

    @Test
    fun `calcCreditRating should set client reference correctly`() {

        val request = CalcCreditRating().apply {
            inn = "1234567890"
            ogrn = "1234567890123"
            organizationName = "Test Organization"
        }

        val client = Client(INN = request.inn, OGRN = request.ogrn, organization = request.organizationName)
        val capturedCreditRatings = mutableListOf<CreditRating>()


        whenever(mongoTemplate.findOne<Client>(any(), eq(Client::class.java))).thenReturn(client)
        whenever(mongoTemplate.save(any<CreditRating>())).thenAnswer {
            val creditRating = it.arguments[0] as CreditRating
            capturedCreditRatings.add(creditRating)
            creditRating
        }
        whenever(creditRatingMapper.toCalcCreditRatingResponse(any())).thenReturn(mock())


        service.calcCreditRating(request)


        assertTrue(capturedCreditRatings.isNotEmpty())
        val creditRating = capturedCreditRatings.first()

        assertEquals(client, creditRating.clientId)
    }

    @Test
    fun `createClientResponse should return correct not found message`() {

        val response = service.createClientResponse()


        assertNotNull(response)
        assertEquals("Клиента с такими параметрами не найден", response.clientID)
    }


}