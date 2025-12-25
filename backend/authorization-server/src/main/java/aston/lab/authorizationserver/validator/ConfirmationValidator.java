package aston.lab.authorizationserver.validator;

import aston.lab.authorizationserver.annotation.ConfirmField;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;

public class ConfirmationValidator implements ConstraintValidator<ConfirmField, Object> {

    private String field;
    private String fieldToCompare;
    private String message;

    @Override
    public void initialize(ConfirmField constraintAnnotation) {
        field = constraintAnnotation.field();
        fieldToCompare = constraintAnnotation.fieldToCompare();
        message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(Object object, ConstraintValidatorContext context) {
        if (object == null) {
            return false;
        }

        Object fieldValue = new BeanWrapperImpl(object).getPropertyValue(field);
        Object fieldMatchValue = new BeanWrapperImpl(object).getPropertyValue(fieldToCompare);

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();

        if (fieldValue == null || fieldMatchValue == null) {
            return false;
        }

        return fieldValue.equals(fieldMatchValue);
    }

}
