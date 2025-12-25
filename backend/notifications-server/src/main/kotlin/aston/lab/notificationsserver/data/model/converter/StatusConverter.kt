package aston.lab.notificationsserver.data.model.converter

import aston.lab.notificationsserver.data.model.enums.Status
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@Converter(autoApply = true)
class StatusConverter : AttributeConverter<Status, String> {

    override fun convertToDatabaseColumn(p0: Status?): String {
        return p0.toString()
    }

    override fun convertToEntityAttribute(p0: String): Status {
        return Status.fromValue(p0)
    }
}
