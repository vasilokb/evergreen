package aston.lab.authorizationserver.validator;

import aston.lab.authorizationserver.annotation.ValidResetCode;
import aston.lab.authorizationserver.validator.validation.ResetCodeValidation;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.factory.annotation.Autowired;

public class ResetCodeValidator implements ConstraintValidator<ValidResetCode, Object> {

    @Autowired
    private ResetCodeValidation resetCodeValidation;

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }

        boolean isValid = resetCodeValidation.isValid(value.toString());

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            context
                    .buildConstraintViolationWithTemplate(resetCodeValidation.message())
                    .addConstraintViolation();
        }

        return isValid;
    }

}
