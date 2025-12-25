package mapper

import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.CreditRating
import aston.lab.bkiserver.generated.calccreditrating.CreditRatingType
import aston.lab.bkiserver.mapper.CreditRatingMapper
import aston.lab.bkiserver.util.Converter
import com.mongodb.assertions.Assertions.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import javax.xml.datatype.XMLGregorianCalendar

class CreditRatingMapperTest {

    private val converter: Converter = mock()
    private val mapper = CreditRatingMapper(converter)


    @Test
    fun `toCalcCreditRating should map score correctly`() {
        // Given
        val creditRating = CreditRating().apply {
            scoreLetter = "B" // Реальное значение из enum
            scoreReason = "Average history"
            scoreDescription = "Reliable client"
        }

        // When
        val result = mapper.toCalcCreditRating(creditRating)

        // Then
        assertNotNull(result)
        assertEquals(CreditRatingType.B, result.letter)
        assertEquals("Average history", result.reason)
        assertEquals("Reliable client", result.description)
    }

    @Test
    fun `should handle null client in credit rating`() {

        val creditRating = CreditRating().apply {
            clientId = null
            scoreLetter = "C"
            scoreReason = "Some reason"
            scoreDescription = "Some description"
        }
        val mockXmlDateTime: XMLGregorianCalendar = mock()

        whenever(converter.toXmlDateTime(any())).thenReturn(mockXmlDateTime)

        val result = mapper.toCalcCreditRatingResponse(creditRating)

        assertNotNull(result)

        assertTrue(result.clientID.contains("null") || result.clientID.isEmpty())
        assertEquals(mockXmlDateTime, result.requestDate)
        assertEquals(CreditRatingType.C, result.score.letter)
    }

    @Test
    fun `should handle all valid score letters`() {
        // Given
        val testCases = listOf("BB", "B", "C", "D")

        testCases.forEach { scoreLetter ->
            val creditRating = CreditRating().apply {
                this.scoreLetter = scoreLetter
                scoreReason = "Test reason for $scoreLetter"
                scoreDescription = "Test description for $scoreLetter"
            }

            val result = mapper.toCalcCreditRating(creditRating)

            val expectedEnum = when (scoreLetter) {
                "BB" -> CreditRatingType.BB
                "B" -> CreditRatingType.B
                "C" -> CreditRatingType.C
                "D" -> CreditRatingType.D
                else -> throw IllegalArgumentException("Unknown score letter: $scoreLetter")
            }
            assertEquals(expectedEnum, result.letter)
            assertEquals("Test reason for $scoreLetter", result.reason)
            assertEquals("Test description for $scoreLetter", result.description)
        }
    }

    @Test
    fun `should preserve original reason and description`() {

        val creditRating = CreditRating().apply {
            scoreLetter = "C"
            scoreReason = "Проблемы с выплатами" // Кириллица
            scoreDescription = "Несколько просроченных платежей"
        }

        val result = mapper.toCalcCreditRating(creditRating)

        assertEquals(CreditRatingType.C, result.letter)
        assertEquals("Проблемы с выплатами", result.reason)
        assertEquals("Несколько просроченных платежей", result.description)
    }

}