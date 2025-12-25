package aston.lab.loanrequest.demo.data.converter;


import aston.lab.loanrequest.demo.data.constant.FormOwnership;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class FormOwnershipConverter implements AttributeConverter<FormOwnership, String> {

    @Override
    public String convertToDatabaseColumn(FormOwnership formOwnership) {
        return formOwnership != null ? formOwnership.getDescription() : null;
    }

    @Override
    public FormOwnership convertToEntityAttribute(String dbData) {
        return FormOwnership.fromValue(dbData);
    }

}
