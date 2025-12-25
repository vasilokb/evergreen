package aston.lab.notificationsserver.converter

import aston.lab.notificationsserver.data.model.converter.StatusConverter
import aston.lab.notificationsserver.data.model.enums.Status
import kotlin.test.Test
import kotlin.test.assertEquals

class StatusConverterTest {

    private val converter = StatusConverter()

    @Test
    fun `convert to database column returns toString`() {
        val db = converter.convertToDatabaseColumn(Status.SENT)
        assertEquals(Status.SENT.name, db)
    }

    @Test
    fun `convert to entity attribute with lowercase returns enum`() {
        val entity = converter.convertToEntityAttribute("SENT")
        assertEquals(Status.SENT, entity)
    }


}
