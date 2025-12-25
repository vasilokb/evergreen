package aston.lab.loanrequest.data.converter;

import aston.lab.loanrequest.data.constant.Purpose;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PurposeConverter implements AttributeConverter<Purpose, String> {

    @Override
    public String convertToDatabaseColumn(Purpose purpose) {
        return purpose == null ? null : purpose.getDescription();
    }

    @Override
    public Purpose convertToEntityAttribute(String dbData) {
        return dbData == null ? null : Purpose.fromValue(dbData);
    }
}
