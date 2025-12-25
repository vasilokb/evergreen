package aston.lab.employeeserver.annotation;

import aston.lab.employeeserver.validator.DateNotNullValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = DateNotNullValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface DateNotNull {

    String message() default "Дата не должна быть пустой при значении поля 'delete' = 'true'";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
