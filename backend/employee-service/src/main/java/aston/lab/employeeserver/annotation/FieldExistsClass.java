package aston.lab.employeeserver.annotation;

import aston.lab.employeeserver.validator.FieldExistsClassValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = FieldExistsClassValidator.class)
public @interface FieldExistsClass {

    String message() default "Поле {value} не входит в состав класса {clazz.getName()}";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * Regexp для исключения символов
     */
    String regexp() default "";

    Class<?> clazz();

}
