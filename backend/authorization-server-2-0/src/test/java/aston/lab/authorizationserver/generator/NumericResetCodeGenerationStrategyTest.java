package aston.lab.authorizationserver.generator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.IntStream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class NumericResetCodeGenerationStrategyTest {

    private final NumericResetCodeGenerationStrategy strategy = new NumericResetCodeGenerationStrategy();

    @Test
    @DisplayName("Должен генерировать код указанной длины")
    void generate_shouldReturnCodeWithSpecifiedLength() {

        int length = 6;

        String result = strategy.generate(length);


        assertThat(result).hasSize(length);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 4, 6, 8, 10, 20})
    @DisplayName("Должен генерировать код разной длины")
    void generate_shouldReturnCodeWithDifferentLengths(int length) {

        String result = strategy.generate(length);


        assertThat(result).hasSize(length);
    }

    @Test
    @DisplayName("Должен генерировать код состоящий только из цифр")
    void generate_shouldReturnOnlyDigits() {

        int length = 10;

        String result = strategy.generate(length);

        assertThat(result).matches("^\\d+$");
    }

    @Test
    @DisplayName("Должен генерировать код с допустимыми цифрами (0-9)")
    void generate_shouldReturnValidDigits() {

        int length = 100;
        String validDigits = "0123456789";


        String result = strategy.generate(length);

        for (char c : result.toCharArray()) {
            assertThat(validDigits).contains(String.valueOf(c));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "1, '^\\d{1}$'",
            "4, '^\\d{4}$'",
            "6, '^\\d{6}$'",
            "8, '^\\d{8}$'"
    })
    @DisplayName("Должен генерировать код правильного формата для разных длин")
    void generate_shouldReturnProperFormatForDifferentLengths(int length, String expectedPattern) {

        String result = strategy.generate(length);

        assertThat(result).hasSize(length);
        assertThat(result).matches(expectedPattern);
    }

    @Test
    @DisplayName("Должен генерировать непустую строку")
    void generate_shouldReturnNonEmptyString() {

        int length = 5;

        String result = strategy.generate(length);

        assertThat(result).isNotEmpty();
        assertThat(result).isNotBlank();
    }

    @Test
    @DisplayName("Должен корректно обрабатывать минимальную длину (1)")
    void generate_shouldHandleMinimumLength() {

        int length = 1;

        String result = strategy.generate(length);

        assertThat(result).hasSize(1);
        assertThat(result).matches("^\\d$");
    }

    @Test
    @DisplayName("Должен генерировать код без ведущих нулей в статистическом смысле")
    void generate_shouldNotHaveLeadingZeroBias() {

        int length = 1;
        int iterations = 1000;

        long zeroCount = IntStream.range(0, iterations)
                .mapToObj(i -> strategy.generate(length))
                .filter(code -> code.equals("0"))
                .count();

        double zeroProbability = (double) zeroCount / iterations;
        assertThat(zeroProbability)
                .isBetween(0.05, 0.15);
    }

}
