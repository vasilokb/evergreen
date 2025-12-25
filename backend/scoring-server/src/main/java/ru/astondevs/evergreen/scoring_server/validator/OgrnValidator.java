package ru.astondevs.evergreen.scoring_server.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import ru.astondevs.evergreen.scoring_server.annotation.ValidInn;
import ru.astondevs.evergreen.scoring_server.annotation.ValidOgrn;

import java.util.regex.Pattern;

@Component
@AllArgsConstructor
public class OgrnValidator implements ConstraintValidator<ValidOgrn, String> {
    private static final Pattern OGRN_PATTERN = Pattern.compile("^\\d{13}$|^\\d{15}$");

    @Override
    public boolean isValid(String inn, ConstraintValidatorContext context) {
        return inn != null && OGRN_PATTERN.matcher(inn).matches();
    }
}
