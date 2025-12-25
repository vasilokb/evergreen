package aston.lab.authorizationserver.validator;

import aston.lab.authorizationserver.annotation.DateNotNull;
import aston.lab.authorizationserver.dto.request.EmployeeDeletionRequestDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DateNotNullValidator implements ConstraintValidator<DateNotNull, EmployeeDeletionRequestDto> {

    @Override
    public void initialize(DateNotNull constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
    }

    @Override
    public boolean isValid(EmployeeDeletionRequestDto value, ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("endDate").addConstraintViolation();
        return (!value.isDeleted() || value.endDate() != null) &&
                (value.isDeleted() || value.endDate() == null);
    }

}
