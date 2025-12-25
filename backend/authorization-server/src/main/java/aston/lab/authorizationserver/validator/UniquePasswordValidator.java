package aston.lab.authorizationserver.validator;

import aston.lab.authorizationserver.annotation.UniquePassword;
import aston.lab.authorizationserver.service.UniquePasswordService;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UniquePasswordValidator implements ConstraintValidator<UniquePassword, String> {

    private final UniquePasswordService uniquePasswordService;

    @Override
    public boolean isValid(String newPassword, ConstraintValidatorContext context) {
        if (newPassword == null || newPassword.isEmpty()) {
            return false;
        }

        return uniquePasswordService.isRevoked(newPassword);
    }

}
