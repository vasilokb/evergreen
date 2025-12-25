package aston.lab.notificationsserver.converter

import aston.lab.notificationsserver.data.model.converter.ChannelConverter
import aston.lab.notificationsserver.data.model.enums.Channel
import kotlin.test.assertEquals
import kotlin.test.Test

class ChannelConverterTest {

    private val converter = ChannelConverter()

    @Test
    fun `convert to database column should return enum name`() {
        val db = converter.convertToDatabaseColumn(Channel.EMAIL)
        assertEquals(Channel.EMAIL.description, db)
    }

    @Test
    fun `convert to entity attribute should accept lowercase and return enum`() {
        val entity = converter.convertToEntityAttribute("email")
        assertEquals(Channel.EMAIL, entity)
    }

}
