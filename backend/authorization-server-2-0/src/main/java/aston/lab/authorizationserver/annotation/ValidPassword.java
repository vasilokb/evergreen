package aston.lab.authorizationserver.annotation;

import aston.lab.authorizationserver.validator.PasswordValidator;
import jakarta.validation.Constraint;
import org.springframework.messaging.handler.annotation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Constraint(validatedBy = PasswordValidator.class)
@Target({ ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassword {

    String message() default "Пароль должен содержать от 8 символов, минимум одна строчная, заглавная, цифра и спецсимвол, без пробелов";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}