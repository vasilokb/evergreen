package aston.lab.notificationsserver.data.model.converter

import aston.lab.notificationsserver.data.model.enums.ServiceSource
import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

@Converter(autoApply = true)
class ServiceSourceConverter: AttributeConverter<ServiceSource, String> {

    override fun convertToDatabaseColumn(p0: ServiceSource): String {
        return p0.description
    }

    override fun convertToEntityAttribute(p0: String): ServiceSource {
        return ServiceSource.fromDescription(p0)
    }
}
