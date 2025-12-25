package aston.lab.loanrequest.data.converter;

import aston.lab.loanrequest.data.constant.FormOwnership;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.Optional;

@Converter(autoApply = true)
public class FormOwnershipConverter implements AttributeConverter<FormOwnership, String> {

    @Override
    public String convertToDatabaseColumn(FormOwnership formOwnership) {
        return formOwnership != null ? formOwnership.getName() : null;
    }

    @Override
    public FormOwnership convertToEntityAttribute(String dbData) {
        return Optional.ofNullable(dbData).map(FormOwnership::fromNameToEnum).orElse(null);
    }
}
