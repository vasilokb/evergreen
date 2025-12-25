package aston.lab.authorizationserver.validation;

import aston.lab.authorizationserver.validator.validation.ResetCodeValidation;
import aston.lab.authorizationserver.validator.validation.ResetCodeValidationStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResetCodeValidationTest {

    @Mock
    private ResetCodeValidationStrategy strategy;

    private ResetCodeValidation resetCodeValidation;
    private final int resetCodeLength = 6;

    @BeforeEach
    void setUp() {
        resetCodeValidation = new ResetCodeValidation(strategy, resetCodeLength);
    }

    @Test
    @DisplayName("Должен делегировать проверку валидности стратегии")
    void isValid_ShouldDelegateToStrategy() {

        String resetCode = "123456";
        when(strategy.isValid(resetCode, resetCodeLength)).thenReturn(true);

        boolean result = resetCodeValidation.isValid(resetCode);

        assertThat(result).isTrue();
        verify(strategy).isValid(resetCode, resetCodeLength);
    }

    @Test
    @DisplayName("Должен возвращать false когда стратегия возвращает false")
    void isValid_WhenStrategyReturnsFalse() {

        String resetCode = "invalid";
        when(strategy.isValid(resetCode, resetCodeLength)).thenReturn(false);

        boolean result = resetCodeValidation.isValid(resetCode);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Должен делегировать получение сообщения стратегии")
    void message_ShouldDelegateToStrategy() {

        String expectedMessage = "Код должен содержать 6 цифр";
        when(strategy.message(resetCodeLength)).thenReturn(expectedMessage);

        String result = resetCodeValidation.message();

        assertThat(result).isEqualTo(expectedMessage);
        verify(strategy).message(resetCodeLength);
    }

    @Test
    @DisplayName("Должен работать с разными длинами кодов")
    void shouldWorkWithDifferentLengths() {

        int customLength = 4;
        ResetCodeValidation validation = new ResetCodeValidation(strategy, customLength);
        when(strategy.isValid("1234", customLength)).thenReturn(true);
        when(strategy.message(customLength)).thenReturn("Код должен содержать 4 цифры");

        assertThat(validation.isValid("1234")).isTrue();
        assertThat(validation.message()).isEqualTo("Код должен содержать 4 цифры");
    }

}