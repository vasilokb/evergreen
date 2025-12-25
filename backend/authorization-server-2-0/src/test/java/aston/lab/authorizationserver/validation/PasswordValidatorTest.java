package aston.lab.authorizationserver.validation;

import aston.lab.authorizationserver.validator.PasswordValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class PasswordValidatorTest {

    private final PasswordValidator validator = new PasswordValidator();

    @Test
    @DisplayName("Должен вернуть true для валидного пароля")
    void isValid_ValidPassword() {

        assertThat(validator.isValid("Password123!", null)).isTrue();
    }

    @Test
    @DisplayName("Должен вернуть false для null пароля")
    void isValid_NullPassword() {
       
        assertThat(validator.isValid(null, null)).isFalse();
    }

}