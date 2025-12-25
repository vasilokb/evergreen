package aston.lab.authorizationserver.annotation;

import aston.lab.authorizationserver.validator.ValidPhotoFileValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPhotoFileValidator.class)
public @interface ValidPhotoFile {

    String message() default "Invalid file";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    long maxSize() default 5 * 1024 * 1024; // 5 MB

    String[] allowedTypes() default {"image/jpeg", "image/png"};

}