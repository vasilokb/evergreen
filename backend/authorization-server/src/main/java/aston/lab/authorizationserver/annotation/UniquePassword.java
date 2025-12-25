package aston.lab.authorizationserver.annotation;

import aston.lab.authorizationserver.validator.UniquePasswordValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = UniquePasswordValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface UniquePassword {

    String message() default "Пароль уже использовался";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
