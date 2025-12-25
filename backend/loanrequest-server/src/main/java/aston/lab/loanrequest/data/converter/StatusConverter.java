package aston.lab.loanrequest.data.converter;

import aston.lab.loanrequest.data.constant.Status;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Optional;

@Converter(autoApply = true)
public class StatusConverter implements AttributeConverter<Status, String> {

    @Override
    public String convertToDatabaseColumn(Status status) {
        return status != null ? status.getValue() : null;
    }

    @Override
    public Status convertToEntityAttribute(String dbData) {
        return Optional.ofNullable(dbData).map(Status::fromValueToEnum).orElse(null);
    }
}
