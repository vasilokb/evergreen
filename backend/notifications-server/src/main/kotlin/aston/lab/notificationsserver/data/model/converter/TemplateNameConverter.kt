package aston.lab.notificationsserver.data.model.converter

import aston.lab.notificationsserver.data.model.enums.TemplateName
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@Converter(autoApply = true)
class TemplateNameConverter : AttributeConverter<TemplateName, String> {
    override fun convertToDatabaseColumn(p0: TemplateName): String {
        return p0.name
    }

    override fun convertToEntityAttribute(p0: String): TemplateName {
        return TemplateName.fromValue(p0)
    }
}