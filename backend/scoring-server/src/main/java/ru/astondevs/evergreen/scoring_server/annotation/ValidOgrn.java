package ru.astondevs.evergreen.scoring_server.annotation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import ru.astondevs.evergreen.scoring_server.validator.InnValidator;
import ru.astondevs.evergreen.scoring_server.validator.OgrnValidator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = OgrnValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidOgrn {

    String message() default "ОГРН должен содержать 13 или 15 цифр";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
