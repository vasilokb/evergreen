package ru.astondevs.evergreen.scoring_server.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import ru.astondevs.evergreen.scoring_server.validator.InnValidator;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = InnValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidInn {

    String message() default "ИНН должен содержать 10 или 12 цифр";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
