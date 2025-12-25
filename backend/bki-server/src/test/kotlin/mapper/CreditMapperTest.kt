package mapper

import aston.lab.bkiserver.data.model.Credit
import aston.lab.bkiserver.data.model.OverdueStatus
import aston.lab.bkiserver.mapper.CreditMapper
import aston.lab.bkiserver.util.Converter
import com.mongodb.assertions.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.math.BigInteger
import java.time.LocalDate
import javax.xml.datatype.XMLGregorianCalendar

class CreditMapperTest {

    private val converter: Converter = mock()
    private val mapper = CreditMapper(converter)

    @Test
    fun `toGenerateResponseActiveCredit should map active credit correctly`() {

        val credit = Credit(
            clientId = "1234567890",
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

        whenever(converter.toXmlDate(credit.startDate!!)).thenReturn(mockXmlDate)


        val result = mapper.toGenerateResponseActiveCredit(credit)


        assertNotNull(result)
        assertEquals(BigInteger.valueOf(50000), result.amountRemaining)
        assertEquals(BigInteger.valueOf(100000), result.totalAmount)
        assertEquals(BigInteger.valueOf(50000), result.paidAmount)
        assertEquals(BigInteger.valueOf(5), result.payments.paymentCount)
        assertEquals(BigInteger.valueOf(10), result.payments.plannedPayments)
        assertEquals(BigInteger.valueOf(3), result.overdue.overdueDays)
        assertEquals("light", result.overdue.overdueStatus)
        assertEquals(mockXmlDate, result.startDate)
    }

    @Test
    fun `toGenerateResponseClosedCredit should map closed credit correctly`() {

        val credit = Credit(
            clientId = "1234567890",
            isClosed = true,
            amountRemaining = 0L,
            totalAmount = 100000L,
            paidAmount = 100000L,
            overdueDays = 0,
            startDate = LocalDate.now().minusYears(1),
            closeDate = LocalDate.now().minusMonths(6),
            overdueStatus = OverdueStatus.NONE
        )
        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(converter.toXmlDate(credit.startDate!!)).thenReturn(mockXmlDate)
        whenever(converter.toXmlDate(credit.closeDate!!)).thenReturn(mockXmlDate)

        val result = mapper.toGenerateResponseClosedCredit(credit)

        assertNotNull(result)
        assertEquals(BigInteger.valueOf(0), result.amountRemaining)
        assertEquals(BigInteger.valueOf(100000), result.totalAmount)
        assertEquals(BigInteger.valueOf(100000), result.paidAmount)
        assertEquals(BigInteger.valueOf(0), result.overdue.overdueDays)
        assertEquals("none", result.overdue.overdueStatus)
        assertEquals(mockXmlDate, result.startDate)
        assertEquals(mockXmlDate, result.closeDate)
    }

    @Test
    fun `should handle all overdue statuses correctly`() {

        val testCases = listOf(
            OverdueStatus.NONE to "none",
            OverdueStatus.LIGHT to "light",
            OverdueStatus.MODERATE to "moderate",
            OverdueStatus.SERVER to "server",
            OverdueStatus.BLOCKING to "blocking"
        )

        testCases.forEach { (status, expectedValue) ->
            val credit = Credit(
                isClosed = false,
                overdueStatus = status,
                amountRemaining = 50000L,
                totalAmount = 100000L,
                startDate = LocalDate.now(),
                paymentsMade = 5,
                paymentsPlanned = 10,
                overdueDays = 3
            )
            val mockXmlDate: XMLGregorianCalendar = mock()

            whenever(converter.toXmlDate(credit.startDate!!)).thenReturn(mockXmlDate)

            val result = mapper.toGenerateResponseActiveCredit(credit)

            assertEquals(expectedValue, result.overdue.overdueStatus)
        }
    }

    @Test
    fun `should handle zero values correctly`() {
        // Given
        val credit = Credit(
            isClosed = false,
            amountRemaining = 0L,
            totalAmount = 0L,
            paidAmount = 0L,
            paymentsMade = 0,
            paymentsPlanned = 0,
            overdueDays = 0,
            startDate = LocalDate.now(),
            overdueStatus = OverdueStatus.NONE
        )
        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(converter.toXmlDate(credit.startDate!!)).thenReturn(mockXmlDate)

        // When
        val result = mapper.toGenerateResponseActiveCredit(credit)

        // Then
        assertNotNull(result)
        assertEquals(BigInteger.ZERO, result.amountRemaining)
        assertEquals(BigInteger.ZERO, result.totalAmount)
        assertEquals(BigInteger.ZERO, result.paidAmount)
        assertEquals(BigInteger.ZERO, result.payments.paymentCount)
        assertEquals(BigInteger.ZERO, result.payments.plannedPayments)
        assertEquals(BigInteger.ZERO, result.overdue.overdueDays)
    }

    @Test
    fun `should handle large numeric values`() {

        val credit = Credit(
            isClosed = false,
            amountRemaining = Long.MAX_VALUE,
            totalAmount = Long.MAX_VALUE,
            paidAmount = Long.MAX_VALUE,
            paymentsMade = Int.MAX_VALUE,
            paymentsPlanned = Int.MAX_VALUE,
            overdueDays = Int.MAX_VALUE,
            startDate = LocalDate.now(),
            overdueStatus = OverdueStatus.BLOCKING
        )
        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(converter.toXmlDate(credit.startDate!!)).thenReturn(mockXmlDate)

        val result = mapper.toGenerateResponseActiveCredit(credit)

        assertNotNull(result)
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE), result.amountRemaining)
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE), result.totalAmount)
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE), result.paidAmount)
        assertEquals(BigInteger.valueOf(Int.MAX_VALUE.toLong()), result.payments.paymentCount)
        assertEquals(BigInteger.valueOf(Int.MAX_VALUE.toLong()), result.payments.plannedPayments)
        assertEquals(BigInteger.valueOf(Int.MAX_VALUE.toLong()), result.overdue.overdueDays)
    }

}