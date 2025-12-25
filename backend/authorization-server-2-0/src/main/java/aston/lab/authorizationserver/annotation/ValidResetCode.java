package aston.lab.authorizationserver.annotation;

import aston.lab.authorizationserver.validator.ResetCodeValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = ResetCodeValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidResetCode {

    String message() default "Invalid Reset Code";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
