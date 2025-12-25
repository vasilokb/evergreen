package controller

import aston.lab.bkiserver.controller.CreditHistoryEndpoint
import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.Credit
import aston.lab.bkiserver.data.model.OverdueStatus
import aston.lab.bkiserver.generated.getcredithistory.GetCreditHistory
import aston.lab.bkiserver.util.Converter
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.*
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Query
import java.time.LocalDate
import javax.xml.datatype.DatatypeFactory

class CreditHistoryEndpointIntegrationTest {

    private lateinit var mongoTemplate: MongoTemplate
    private lateinit var converter: Converter
    private lateinit var endpoint: CreditHistoryEndpoint

    @BeforeEach
    fun setUp() {
        mongoTemplate = mock()
        converter = mock()
        endpoint = CreditHistoryEndpoint(mongoTemplate, converter)
    }

    @Test
    fun `should return client data when client exists`() {

        val inn = "1234567890"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val client = Client(INN = inn, organization = "Test Organization")
        val mockXmlDate = DatatypeFactory.newInstance().newXMLGregorianCalendar()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenReturn(emptyList())
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Test Organization", response.client.companyName)
        assertEquals(inn, response.client.inn)
        assertNull(response.activeCredits)
        assertNull(response.closedCredits)
    }

    @Test
    fun `should return not found when client does not exist`() {

        val inn = "non-existent-inn"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val mockXmlDate = DatatypeFactory.newInstance().newXMLGregorianCalendar()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(null)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Клиент с указанным ИНН не найден в базе данных", response.client.companyName)
        assertEquals(inn, response.client.inn)
        assertNull(response.activeCredits)
        assertNull(response.closedCredits)
    }

    @Test
    fun `should return active credits when they exist`() {

        val inn = "1234567890"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val client = Client(INN = inn, organization = "Test Organization")
        val activeCredit = Credit(
            clientId = inn,
            isClosed = false,
            amountRemaining = 50000L,
            totalAmount = 100000L,
            paidAmount = 50000L,
            paymentsMade = 5,
            paymentsPlanned = 10,
            overdueDays = 3,
            startDate = LocalDate.now().minusMonths(2),
            overdueStatus = OverdueStatus.LIGHT
        )
        val mockXmlDate = DatatypeFactory.newInstance().newXMLGregorianCalendar()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenReturn(listOf(activeCredit))
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Test Organization", response.client.companyName)
        assertNotNull(response.activeCredits)
        assertEquals(1, response.activeCredits!!.credit.size)
        assertNull(response.closedCredits)
    }

    @Test
    fun `should return closed credits when they exist`() {

        val inn = "1234567890"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val client = Client(INN = inn, organization = "Test Organization")
        val closedCredit = Credit(
            clientId = inn,
            isClosed = true,
            amountRemaining = 0L,
            totalAmount = 50000L,
            paidAmount = 50000L,
            overdueDays = 0,
            startDate = LocalDate.now().minusYears(1),
            closeDate = LocalDate.now().minusMonths(6),
            overdueStatus = OverdueStatus.NONE
        )
        val mockXmlDate = DatatypeFactory.newInstance().newXMLGregorianCalendar()

        var callCount = 0
        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenAnswer {
            callCount++
            when (callCount) {
                1 -> emptyList<Credit>()
                2 -> listOf(closedCredit)
                else -> emptyList()
            }
        }
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)
        
        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Test Organization", response.client.companyName)
        assertNull(response.activeCredits)
        assertNotNull(response.closedCredits)
        assertEquals(1, response.closedCredits!!.credit.size)
    }
}