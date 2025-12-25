package aston.lab.employeeserver.validator;

import aston.lab.employeeserver.annotation.DateNotNull;
import aston.lab.employeeserver.dto.request.EmployeeDeletionRequestDto;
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
        return (!value.getDeleted() || value.getEndDate() != null) &&
                (value.getDeleted() || value.getEndDate() == null);
    }

}
