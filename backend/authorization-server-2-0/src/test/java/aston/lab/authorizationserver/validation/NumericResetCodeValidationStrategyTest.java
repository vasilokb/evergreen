package aston.lab.authorizationserver.validation;

import aston.lab.authorizationserver.validator.validation.NumericResetCodeValidationStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class NumericResetCodeValidationStrategyTest {

    private final NumericResetCodeValidationStrategy strategy = new NumericResetCodeValidationStrategy();

    @Test
    @DisplayName("Должен вернуть true для валидного числового кода")
    void isValid_ValidNumericCode() {

        assertThat(strategy.isValid("123456", 6)).isTrue();
    }

    @Test
    @DisplayName("Должен вернуть false для кода с буквами")
    void isValid_CodeWithLetters() {

        assertThat(strategy.isValid("12A456", 6)).isFalse();
    }

    @Test
    @DisplayName("Должен вернуть false для кода с специальными символами")
    void isValid_CodeWithSpecialCharacters() {

        assertThat(strategy.isValid("12-456", 6)).isFalse();
    }

    @Test
    @DisplayName("Должен вернуть false для кода неправильной длины")
    void isValid_WrongLength() {

        assertThat(strategy.isValid("12345", 6)).isFalse(); // слишком короткий
        assertThat(strategy.isValid("1234567", 6)).isFalse(); // слишком длинный
    }

    @Test
    @DisplayName("Должен вернуть false для пустой строки")
    void isValid_EmptyString() {

        assertThat(strategy.isValid("", 6)).isFalse();
    }

    @Test
    @DisplayName("Должен работать с разными длинами кодов")
    void isValid_WithDifferentLengths() {

        assertThat(strategy.isValid("1234", 4)).isTrue();
        assertThat(strategy.isValid("123456", 6)).isTrue();
        assertThat(strategy.isValid("12345678", 8)).isTrue();
    }

    @Test
    @DisplayName("Должен возвращать правильное сообщение")
    void message_ShouldReturnCorrectMessage() {

        assertThat(strategy.message(6)).isEqualTo("Код восстановления должен состоять из 6 чисел");
    }

}