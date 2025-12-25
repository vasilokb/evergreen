package aston.lab.authorizationserver.validator;

import aston.lab.authorizationserver.annotation.ValidPassword;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

    // Пароль от 8 символов, минимум одна строчная, заглавная, цифра и спецсимвол
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?!.*\\s)(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+=\\-\\[\\]{};:'\"\\\\|,.<>/?]).{8,}$");

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

}