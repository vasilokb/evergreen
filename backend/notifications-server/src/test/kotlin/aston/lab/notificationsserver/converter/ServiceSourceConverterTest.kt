package aston.lab.notificationsserver.converter

import aston.lab.notificationsserver.data.model.converter.ServiceSourceConverter
import aston.lab.notificationsserver.data.model.enums.ServiceSource
import kotlin.test.Test
import kotlin.test.assertEquals

class ServiceSourceConverterTest {

    private val converter = ServiceSourceConverter()

    @Test
    fun `convert to database column returns toString`() {
        val db = converter.convertToDatabaseColumn(ServiceSource.CLIENT)
        assertEquals(ServiceSource.CLIENT.description, db)
    }

    @Test
    fun `convert to entity attribute with mixed case returns enum`() {
        val entity = converter.convertToEntityAttribute("MS Client")
        assertEquals(ServiceSource.CLIENT, entity)
    }

}
