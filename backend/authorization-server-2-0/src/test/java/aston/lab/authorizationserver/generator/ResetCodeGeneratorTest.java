package aston.lab.authorizationserver.generator;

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
class ResetCodeGeneratorTest {

    @Mock
    private ResetCodeGeneratorStrategy strategy;

    private ResetCodeGenerator resetCodeGenerator;
    private final int resetCodeLength = 6;

    @BeforeEach
    void setUp() {
        resetCodeGenerator = new ResetCodeGenerator(strategy, resetCodeLength);
    }

    @Test
    @DisplayName("Должен вызывать стратегию с правильной длиной кода")
    void generate_ShouldCallStrategyWithCorrectLength() {

        String expectedCode = "123456";
        when(strategy.generate(resetCodeLength)).thenReturn(expectedCode);

        String result = resetCodeGenerator.generate();

        verify(strategy).generate(resetCodeLength);
        assertThat(result).isEqualTo(expectedCode);
    }

    @Test
    @DisplayName("Должен возвращать код, сгенерированный стратегией")
    void generate_ShouldReturnCodeFromStrategy() {

        String expectedCode = "654321";
        when(strategy.generate(resetCodeLength)).thenReturn(expectedCode);

        String result = resetCodeGenerator.generate();

        assertThat(result).isEqualTo(expectedCode);
    }

    @Test
    @DisplayName("Должен корректно работать с нулевой длиной")
    void generate_WithZeroLength_ShouldWork() {

        ResetCodeGenerator generator = new ResetCodeGenerator(strategy, 0);
        when(strategy.generate(0)).thenReturn("");

        String result = generator.generate();

        assertThat(result).isEmpty();
        verify(strategy).generate(0);
    }

    @Test
    @DisplayName("Должен корректно обрабатывать специальные символы в коде")
    void generate_WithSpecialCharacters_ShouldWork() {

        String codeWithSpecialChars = "A@B#C$";
        when(strategy.generate(resetCodeLength)).thenReturn(codeWithSpecialChars);

        String result = resetCodeGenerator.generate();

        assertThat(result).isEqualTo(codeWithSpecialChars);
    }

    @Test
    @DisplayName("Должен возвращать код правильной длины")
    void generate_ShouldReturnCodeOfCorrectLength() {

        int testLength = 8;
        ResetCodeGenerator generator = new ResetCodeGenerator(strategy, testLength);
        String expectedCode = "12345678";
        when(strategy.generate(testLength)).thenReturn(expectedCode);

        String result = generator.generate();
        
        assertThat(result).hasSize(testLength);
    }
}
