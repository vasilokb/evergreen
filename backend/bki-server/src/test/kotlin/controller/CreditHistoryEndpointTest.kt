package controller

import aston.lab.bkiserver.controller.CreditHistoryEndpoint
import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.Credit
import aston.lab.bkiserver.data.model.OverdueStatus
import aston.lab.bkiserver.generated.getcredithistory.GetCreditHistory
import aston.lab.bkiserver.util.Converter
import com.mongodb.assertions.Assertions.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Query
import java.time.LocalDate
import javax.xml.datatype.XMLGregorianCalendar

@ExtendWith(MockitoExtension::class)
class CreditHistoryEndpointTest {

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
    fun `getCreditHistory should return client data when client exists`() {
      
        val inn = "1234567890"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val client = Client(INN = inn, organization = "Test Organization")
        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenReturn(emptyList())

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Test Organization", response.client.companyName)
        assertEquals(inn, response.client.inn)
        assertNull(response.activeCredits)
        assertNull(response.closedCredits)

        verify(mongoTemplate).findOne(any<Query>(), eq(Client::class.java))
        verify(mongoTemplate, times(2)).find(any<Query>(), eq(Credit::class.java))
    }

    @Test
    fun `getCreditHistory should return not found when client does not exist`() {

        val inn = "non-existent-inn"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(null)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Клиент с указанным ИНН не найден в базе данных", response.client.companyName)
        assertEquals(inn, response.client.inn)
        assertNull(response.activeCredits)
        assertNull(response.closedCredits)

        verify(mongoTemplate).findOne(any<Query>(), eq(Client::class.java))
        verify(mongoTemplate, never()).find(any<Query>(), eq(Credit::class.java))
    }

    @Test
    fun `getCreditHistory should return active credits when they exist`() {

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

        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)

        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenReturn(listOf(activeCredit))

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Test Organization", response.client.companyName)
        assertNotNull(response.activeCredits)
        assertEquals(1, response.activeCredits!!.credit.size)
        assertNull(response.closedCredits)
    }

    @Test
    fun `getCreditHistory should return closed credits when they exist`() {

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

        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)


        var callCount = 0
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenAnswer {
            callCount++
            when (callCount) {
                1 -> emptyList<Credit>()
                2 -> listOf(closedCredit)
                else -> emptyList()
            }
        }

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Test Organization", response.client.companyName)
        assertNull(response.activeCredits)
        assertNotNull(response.closedCredits)
        assertEquals(1, response.closedCredits!!.credit.size)
    }

    @Test
    fun `getCreditHistory should return both active and closed credits when they exist`() {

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

        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)

        var callCount = 0
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenAnswer {
            callCount++
            when (callCount) {
                1 -> listOf(activeCredit)
                2 -> listOf(closedCredit)
                else -> emptyList()
            }
        }

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertEquals("Test Organization", response.client.companyName)
        assertNotNull(response.activeCredits)
        assertEquals(1, response.activeCredits!!.credit.size)
        assertNotNull(response.closedCredits)
        assertEquals(1, response.closedCredits!!.credit.size)
    }

    @Test
    fun `getCreditHistory should filter out closed credits without close date`() {
        // Given
        val inn = "1234567890"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val client = Client(INN = inn, organization = "Test Organization")

        val closedCreditWithDate = Credit(
            clientId = inn,
            isClosed = true,
            amountRemaining = 0L,
            totalAmount = 100000L,
            paidAmount = 100000L,
            overdueDays = 0,
            startDate = LocalDate.now().minusYears(1),
            closeDate = LocalDate.now().minusMonths(6),
            overdueStatus = OverdueStatus.NONE
        )
        val closedCreditWithoutDate = Credit(
            clientId = inn,
            isClosed = true,
            closeDate = null,
            overdueStatus = OverdueStatus.MODERATE
        )

        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)

        var callCount = 0
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenAnswer {
            callCount++
            when (callCount) {
                1 -> emptyList<Credit>()
                2 -> listOf(closedCreditWithDate, closedCreditWithoutDate)
                else -> emptyList()
            }
        }

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertNotNull(response.closedCredits)

        assertEquals(1, response.closedCredits!!.credit.size)
    }

    @Test
    fun `getCreditHistory should handle all overdue statuses correctly`() {

        val inn = "1234567890"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val client = Client(INN = inn, organization = "Test Organization")

        val testCredits = listOf(
            OverdueStatus.NONE to 0,
            OverdueStatus.LIGHT to 3,
            OverdueStatus.MODERATE to 7,
            OverdueStatus.SERVER to 15,
            OverdueStatus.BLOCKING to 30
        ).map { (status, days) ->
            Credit(
                clientId = inn,
                isClosed = false,
                amountRemaining = 50000L,
                totalAmount = 100000L,
                paidAmount = 50000L,
                paymentsMade = 5,
                paymentsPlanned = 10,
                overdueDays = days,
                startDate = LocalDate.now().minusMonths(2),
                overdueStatus = status
            )
        }

        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenReturn(testCredits)

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertNotNull(response.activeCredits)
        assertEquals(5, response.activeCredits!!.credit.size)

        val overdueStatuses = response.activeCredits.credit.map { it.overdue.overdueStatus }
        assertTrue(overdueStatuses.containsAll(listOf("none", "light", "moderate", "server", "blocking")))
    }

    @Test
    fun `getCreditHistory should handle multiple credits with correct mapping`() {

        val inn = "1234567890"
        val request = GetCreditHistory().apply {
            client = GetCreditHistory.Client().apply { this.inn = inn }
        }
        val client = Client(INN = inn, organization = "Test Organization")

        val credits = listOf(
            Credit(
                clientId = inn,
                isClosed = false,
                amountRemaining = 30000L,
                totalAmount = 60000L,
                paidAmount = 30000L,
                paymentsMade = 3,
                paymentsPlanned = 6,
                overdueDays = 0,
                startDate = LocalDate.now().minusMonths(1),
                overdueStatus = OverdueStatus.NONE
            ),
            Credit(
                clientId = inn,
                isClosed = false,
                amountRemaining = 70000L,
                totalAmount = 140000L,
                paidAmount = 70000L,
                paymentsMade = 7,
                paymentsPlanned = 14,
                overdueDays = 5,
                startDate = LocalDate.now().minusMonths(3),
                overdueStatus = OverdueStatus.MODERATE
            )
        )

        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(client)
        whenever(converter.toXmlDate(any())).thenReturn(mockXmlDate)
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenReturn(credits)

        val response = endpoint.getCreditHistory(request)

        assertNotNull(response)
        assertNotNull(response.activeCredits)
        assertEquals(2, response.activeCredits!!.credit.size)

        val firstCredit = response.activeCredits.credit[0]
        assertEquals(30000L, firstCredit.amountRemaining.toLong())
        assertEquals(60000L, firstCredit.totalAmount.toLong())
        assertEquals(30000L, firstCredit.paidAmount.toLong())
        assertEquals(3L, firstCredit.payments.paymentCount.toLong())
        assertEquals(6L, firstCredit.payments.plannedPayments.toLong())
        assertEquals("none", firstCredit.overdue.overdueStatus)

        val secondCredit = response.activeCredits.credit[1]
        assertEquals(70000L, secondCredit.amountRemaining.toLong())
        assertEquals(140000L, secondCredit.totalAmount.toLong())
        assertEquals(70000L, secondCredit.paidAmount.toLong())
        assertEquals(7L, secondCredit.payments.paymentCount.toLong())
        assertEquals(14L, secondCredit.payments.plannedPayments.toLong())
        assertEquals("moderate", secondCredit.overdue.overdueStatus)

    }

}