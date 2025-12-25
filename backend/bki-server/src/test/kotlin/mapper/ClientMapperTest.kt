package mapper

import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.mapper.ClientMapper
import aston.lab.bkiserver.util.Converter
import com.mongodb.assertions.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.LocalDate
import javax.xml.datatype.XMLGregorianCalendar

class ClientMapperTest {

    private val converter: Converter = mock()
    private val mapper = ClientMapper(converter)

    @Test
    fun `toGenerateResponseClient should map client correctly`() {

        val client = Client(
            INN = "1234567890",
            organization = "Test Organization",
            requestDate = LocalDate.now()
        )
        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(converter.toXmlDate(client.requestDate)).thenReturn(mockXmlDate)

        val result = mapper.toGenerateResponseClient(client)

        assertNotNull(result)
        assertEquals("1234567890", result.inn)
        assertEquals("Test Organization", result.organizationName)
        assertEquals(mockXmlDate, result.requestDate)
    }

    @Test
    fun `toGenerateResponseClient should handle empty strings`() {

        val client = Client(
            INN = "",
            organization = "",
            requestDate = LocalDate.now()
        )
        val mockXmlDate: XMLGregorianCalendar = mock()

        whenever(converter.toXmlDate(client.requestDate)).thenReturn(mockXmlDate)

        val result = mapper.toGenerateResponseClient(client)

        assertNotNull(result)
        assertEquals("", result.inn)
        assertEquals("", result.organizationName)
        assertEquals(mockXmlDate, result.requestDate)
    }

}
