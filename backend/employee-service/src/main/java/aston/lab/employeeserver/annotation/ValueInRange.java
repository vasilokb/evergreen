package aston.lab.employeeserver.annotation;

import aston.lab.employeeserver.validator.ValueInRangeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ValueInRangeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValueInRange {

    String message() default "Значение вне диапазона";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    int[] values();

}
