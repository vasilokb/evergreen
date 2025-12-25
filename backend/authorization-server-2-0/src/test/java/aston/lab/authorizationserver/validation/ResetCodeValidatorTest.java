package aston.lab.authorizationserver.validation;

import aston.lab.authorizationserver.validator.ResetCodeValidator;
import aston.lab.authorizationserver.validator.validation.ResetCodeValidation;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResetCodeValidatorTest {

    @Mock
    private ResetCodeValidation resetCodeValidation;

    @Mock
    private ConstraintValidatorContext context;

    @Mock
    private ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder;

    private ResetCodeValidator validator;

    @BeforeEach
    void setUp() throws Exception {
        validator = new ResetCodeValidator();
        Field field = ResetCodeValidator.class.getDeclaredField("resetCodeValidation");
        field.setAccessible(true);
        field.set(validator, resetCodeValidation);
    }

    @Test
    @DisplayName("Должен вернуть false для null значения")
    void isValid_NullValue() {

        boolean result = validator.isValid(null, context);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Должен делегировать проверку ResetCodeValidation")
    void isValid_ShouldDelegateToResetCodeValidation() {

        String resetCode = "123456";
        when(resetCodeValidation.isValid(resetCode)).thenReturn(true);

        boolean result = validator.isValid(resetCode, context);

        assertThat(result).isTrue();
        verify(resetCodeValidation).isValid(resetCode);
    }

    @Test
    @DisplayName("Должен настраивать контекст ошибки для невалидного кода")
    void isValid_ShouldConfigureErrorContextForInvalidCode() {

        String resetCode = "invalid";
        String errorMessage = "Неверный формат кода";

        when(resetCodeValidation.isValid(resetCode)).thenReturn(false);
        when(resetCodeValidation.message()).thenReturn(errorMessage);
        when(context.buildConstraintViolationWithTemplate(errorMessage)).thenReturn(violationBuilder);

        boolean result = validator.isValid(resetCode, context);

        assertThat(result).isFalse();
        verify(context).disableDefaultConstraintViolation();
        verify(context).buildConstraintViolationWithTemplate(errorMessage);
        verify(violationBuilder).addConstraintViolation();
    }

}