package aston.lab.authorizationserver.generator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@ExtendWith(MockitoExtension.class)
class PasswordGeneratorTest {

    private PasswordGenerator passwordGenerator;

    @BeforeEach
    void setUp() {
        passwordGenerator = new PasswordGenerator();
    }

    @Test
    @DisplayName("Должен генерировать пароль правильной длины")
    void generate_ShouldReturnPasswordWithCorrectLength() {

        String password = passwordGenerator.generate();

        assertThat(password).hasSize(16);
    }

    @Test
    @DisplayName("Должен содержать хотя бы одну заглавную букву")
    void generate_ShouldContainAtLeastOneUpperCase() {

        String password = passwordGenerator.generate();

        assertThat(password).matches(".*[A-Z].*");
    }

    @Test
    @DisplayName("Должен содержать хотя бы одну строчную букву")
    void generate_ShouldContainAtLeastOneLowerCase() {

        String password = passwordGenerator.generate();

        assertThat(password).matches(".*[a-z].*");
    }

    @Test
    @DisplayName("Должен содержать хотя бы одну цифру")
    void generate_ShouldContainAtLeastOneDigit() {

        String password = passwordGenerator.generate();

        assertThat(password).matches(".*\\d.*");
    }

    @Test
    @DisplayName("Должен содержать хотя бы один специальный символ")
    void generate_ShouldContainAtLeastOneSpecialCharacter() {

        String password = passwordGenerator.generate();

        assertThat(password).matches(".*[!@#$%^&*].*");
    }

    @Test
    @DisplayName("Должен содержать только разрешенные символы")
    void generate_ShouldContainOnlyAllowedCharacters() {

        String allowedChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ" +
                "abcdefghijklmnopqrstuvwxyz" +
                "0123456789" +
                "!@#$%^&*";

        String password = passwordGenerator.generate();

        for (char c : password.toCharArray()) {
            assertThat(allowedChars).contains(String.valueOf(c));
        }
    }

    @Test
    @DisplayName("Пароль должен быть хорошо перемешан")
    void generate_ShouldShuffleCharacters() {

        String password = passwordGenerator.generate();

        boolean isWellShuffled = !password.matches("^[A-Z][a-z]\\d[!@#$%^&*].*");
        assertThat(isWellShuffled).isTrue();
    }
}
