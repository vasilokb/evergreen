package aston.lab.employeeserver.validator;

import aston.lab.employeeserver.annotation.ValueInRange;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;

public class ValueInRangeValidator implements ConstraintValidator<ValueInRange, Integer> {

    int[] values;

    @Override
    public void initialize(ValueInRange constraintAnnotation) {
        ConstraintValidator.super.initialize(constraintAnnotation);
        values = constraintAnnotation.values();
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        return Arrays.stream(values).anyMatch(v -> v == value);
    }

}
