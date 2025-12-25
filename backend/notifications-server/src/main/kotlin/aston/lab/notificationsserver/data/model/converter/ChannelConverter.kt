package aston.lab.notificationsserver.data.model.converter

import aston.lab.notificationsserver.data.model.enums.Channel
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@Converter(autoApply = true)
class ChannelConverter : AttributeConverter<Channel, String> {

    override fun convertToDatabaseColumn(p0: Channel): String {
        return p0.description
    }

    override fun convertToEntityAttribute(p0: String): Channel {
        return Channel.fromDescription(p0)
    }
}
