package aston.lab.employeeserver.validator;

import aston.lab.employeeserver.annotation.FieldExistsClass;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.lang.reflect.Field;
import java.util.Arrays;

public class FieldExistsClassValidator implements ConstraintValidator<FieldExistsClass, String> {

    private Class<?> clazz;
    private String regexp;

    @Override
    public void initialize(FieldExistsClass constraintAnnotation) {
        this.clazz = constraintAnnotation.clazz();
        this.regexp = constraintAnnotation.regexp();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return Arrays.stream(clazz.getDeclaredFields()).map(Field::getName).toList()
                .contains(value.replaceAll(regexp, ""));
    }

}
