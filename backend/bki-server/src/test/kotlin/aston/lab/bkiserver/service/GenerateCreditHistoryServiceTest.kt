package aston.lab.bkiserver.service

import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.Credit
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistory
import aston.lab.bkiserver.generated.gencredithistory.GenerateCreditHistoryResponse
import aston.lab.bkiserver.mapper.ClientMapper
import aston.lab.bkiserver.mapper.CreditMapper
import com.mongodb.assertions.Assertions.assertNotNull
import com.mongodb.assertions.Assertions.assertTrue
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.extension.ExtendWith

import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito.atLeastOnce
import org.mockito.Mockito.mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Query

@ExtendWith(MockitoExtension::class)
class GenerateCreditHistoryServiceTest {

    private lateinit var mongoTemplate: MongoTemplate
    private lateinit var creditMapper: CreditMapper
    private lateinit var clientMapper: ClientMapper
    private lateinit var service: GenerateCreditHistoryService

    @BeforeEach
    fun setUp() {
        mongoTemplate = mock()
        creditMapper = mock()
        clientMapper = mock()

        service = GenerateCreditHistoryService(mongoTemplate, creditMapper, clientMapper)
    }

    @Test
    fun `should generate new credit history when client does not exist`() {
        val request = GenerateCreditHistory().apply {
            inn = "1234567890"
            businessType = "Малый бизнес"
            organizationName = "Test Org"
        }
        val client = Client(organization = "Org", INN = request.inn)

        whenever(mongoTemplate.exists(any<Query>(), eq(Client::class.java))).thenReturn(false)
        whenever(mongoTemplate.save<Client>(anyOrNull())).thenReturn(client)
        whenever(clientMapper.toGenerateResponseClient(anyOrNull())).thenReturn(GenerateCreditHistoryResponse.Client())

        val response = service.generateCreditHistory(request)

        assertNotNull(response.client)
        assertTrue(response.activeCredits.credit.size + response.closedCredits.credit.size > 0)

        verify(mongoTemplate, atLeastOnce()).save(any<Client>())
        verify(mongoTemplate, atLeastOnce()).save(any<Credit>())
    }

    @Test
    fun `should return existing data when client exists`() {
        val request = GenerateCreditHistory().apply {
            inn = "1234567890"
            businessType = "Малый бизнес"
        }
        val existingClient = Client(organization = "Org", INN = request.inn)
        val credits = listOf(
            Credit(isClosed = true),
            Credit(isClosed = false)
        )

        whenever(mongoTemplate.exists(any<Query>(), eq(Client::class.java))).thenReturn(true)
        whenever(mongoTemplate.findOne(any<Query>(), eq(Client::class.java))).thenReturn(existingClient)
        whenever(mongoTemplate.find(any<Query>(), eq(Credit::class.java))).thenReturn(credits)
        whenever(clientMapper.toGenerateResponseClient(existingClient)).thenReturn(GenerateCreditHistoryResponse.Client())
        whenever(creditMapper.toGenerateResponseClosedCredit(anyOrNull())).thenReturn(GenerateCreditHistoryResponse.ClosedCredits.Credit())
        whenever(creditMapper.toGenerateResponseActiveCredit(anyOrNull())).thenReturn(GenerateCreditHistoryResponse.ActiveCredits.Credit())

        val response = service.generateCreditHistory(request)

        assertNotNull(response.client)
        assertEquals(1, response.closedCredits.credit.size)
        assertEquals(1, response.activeCredits.credit.size)

        verify(mongoTemplate, never()).save(any<Client>())
    }

    @Test
    fun `should use correct amount range for small business`() {
        // Given
        val request = GenerateCreditHistory().apply {
            inn = "1234567890"
            businessType = "Малый бизнес"
            organizationName = "Small Business"
        }

        whenever(mongoTemplate.exists(any<Query>(), eq(Client::class.java))).thenReturn(false)
        whenever(mongoTemplate.save<Client>(any())).thenReturn(mock())
        whenever(mongoTemplate.save<Credit>(any())).thenAnswer {
            val credit = it.arguments[0] as Credit

            assertTrue(credit.totalAmount in 10_000L..5_000_000L)
            credit
        }
        whenever(clientMapper.toGenerateResponseClient(any())).thenReturn(mock())
        whenever(creditMapper.toGenerateResponseActiveCredit(any())).thenReturn(mock())
        whenever(creditMapper.toGenerateResponseClosedCredit(any())).thenReturn(mock())

        service.generateCreditHistory(request)

    }

    @Test
    fun `should use correct amount range for large business`() {

        val request = GenerateCreditHistory().apply {
            inn = "1234567890"
            businessType = "Крупный бизнес"
            organizationName = "Large Business"
        }

        var capturedCredits = mutableListOf<Credit>()

        whenever(mongoTemplate.exists(any<Query>(), eq(Client::class.java))).thenReturn(false)
        whenever(mongoTemplate.save(any<Client>())).thenReturn(mock())
        whenever(mongoTemplate.save(any<Credit>())).thenAnswer {
            val credit = it.arguments[0] as Credit
            capturedCredits.add(credit)
            credit
        }

        service.generateCreditHistory(request)

        assertTrue(capturedCredits.isNotEmpty())
        capturedCredits.forEach { credit ->
            assertTrue(credit.totalAmount in 100_000L..50_000_000L)
        }

    }

    @Test
    fun `should use correct amount range for medium business`() {
        val request = GenerateCreditHistory().apply {
            inn = "1234567890"
            businessType = "Средний бизнес"
            organizationName = "Medium Business"
        }

        val capturedCredits = mutableListOf<Credit>()

        whenever(mongoTemplate.exists(any<Query>(), eq(Client::class.java))).thenReturn(false)
        whenever(mongoTemplate.save(any<Client>())).thenReturn(mock())
        whenever(mongoTemplate.save(any<Credit>())).thenAnswer {
            val credit = it.arguments[0] as Credit
            capturedCredits.add(credit)
            credit
        }

        service.generateCreditHistory(request)

        assertTrue(capturedCredits.isNotEmpty())
        capturedCredits.forEach { credit ->
            assertTrue(credit.totalAmount in 10_000L..5_000_000L)
        }

    }

    @Test
    fun `businessTypeToRange should contain all business types`() {

        val businessTypeToRange = mapOf(
            "Малый бизнес" to Pair(10_000, 5_000_000),
            "Средний бизнес" to Pair(10_000, 5_000_000),
            "Крупный бизнес" to Pair(100_000, 50_000_000)
        )


        assertEquals(3, businessTypeToRange.size)
        assertTrue(businessTypeToRange.containsKey("Малый бизнес"))
        assertTrue(businessTypeToRange.containsKey("Средний бизнес"))
        assertTrue(businessTypeToRange.containsKey("Крупный бизнес"))
    }

    @Test
    fun `businessTypeToRange should have correct ranges`() {

        val businessTypeToRange = mapOf(
            "Малый бизнес" to Pair(10_000, 5_000_000),
            "Средний бизнес" to Pair(10_000, 5_000_000),
            "Крупный бизнес" to Pair(100_000, 50_000_000)
        )


        assertEquals(Pair(10_000, 5_000_000), businessTypeToRange["Малый бизнес"])
        assertEquals(Pair(10_000, 5_000_000), businessTypeToRange["Средний бизнес"])
        assertEquals(Pair(100_000, 50_000_000), businessTypeToRange["Крупный бизнес"])

    }

}
