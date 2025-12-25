package ru.astondevs.evergreen.scoring_server.validator;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import ru.astondevs.evergreen.scoring_server.annotation.ValidInn;

@Component
@AllArgsConstructor
public class InnValidator implements ConstraintValidator<ValidInn, String> {
    private static final Pattern INN_PATTERN = Pattern.compile("^\\d{10}$|^\\d{12}$");

    @Override
    public boolean isValid(String inn, ConstraintValidatorContext context) {
        return inn != null && INN_PATTERN.matcher(inn).matches();
    }
}
