package aston.lab.authorizationserver.generator;

import aston.lab.authorizationserver.config.Argon2Properties;
import org.bouncycastle.crypto.params.Argon2Parameters;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Base64;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HashPasswordGeneratorTest {

    @Mock
    private Argon2Properties argon2Properties;

    @InjectMocks
    private HashPasswordGenerator hashPasswordGenerator;

    @BeforeEach
    void setUp() {

        when(argon2Properties.getSaltLength()).thenReturn(16);
        when(argon2Properties.getHashLength()).thenReturn(32);
        when(argon2Properties.getMemory()).thenReturn(65536);
        when(argon2Properties.getIterations()).thenReturn(3);
        when(argon2Properties.getParallelism()).thenReturn(4);
        when(argon2Properties.getArgonType()).thenReturn(Argon2Parameters.ARGON2_id);
    }

    @Test
    void generatePasswordHashSalt_shouldReturnValidFormat() {

        String password = "testPassword123";

        String result = hashPasswordGenerator.generatePasswordHashSalt(password);

        assertThat(result).isNotNull();
        assertThat(result).contains("$");

        String[] parts = result.split("\\$");
        assertThat(parts).hasSize(2);

        assertThat(isValidBase64(parts[0])).isTrue();
        assertThat(isValidBase64(parts[1])).isTrue();

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] hash = Base64.getDecoder().decode(parts[1]);
        assertThat(salt).hasSize(argon2Properties.getSaltLength());
        assertThat(hash).hasSize(argon2Properties.getHashLength());
    }

    @Test
    void generatePasswordHashSalt_shouldProduceDifferentHashesForSamePassword() {

        String password = "samePassword";

        String hash1 = hashPasswordGenerator.generatePasswordHashSalt(password);
        String hash2 = hashPasswordGenerator.generatePasswordHashSalt(password);

        assertThat(hash1).isNotEqualTo(hash2);

        assertThat(hashPasswordGenerator.verifyPassword(password, hash1)).isTrue();
        assertThat(hashPasswordGenerator.verifyPassword(password, hash2)).isTrue();
    }

    @Test
    void verifyPassword_shouldReturnTrueForCorrectPassword() {

        String password = "correctPassword";
        String dbHash = hashPasswordGenerator.generatePasswordHashSalt(password);

        boolean result = hashPasswordGenerator.verifyPassword(password, dbHash);

        assertThat(result).isTrue();
    }

    @Test
    void verifyPassword_shouldReturnFalseForIncorrectPassword() {

        String originalPassword = "originalPassword";
        String wrongPassword = "wrongPassword";
        String dbHash = hashPasswordGenerator.generatePasswordHashSalt(originalPassword);

        boolean result = hashPasswordGenerator.verifyPassword(wrongPassword, dbHash);

        assertThat(result).isFalse();
    }

    @Test
    void verifyPassword_shouldReturnFalseForEmptyPassword() {

        String originalPassword = "originalPassword";
        String emptyPassword = "";
        String dbHash = hashPasswordGenerator.generatePasswordHashSalt(originalPassword);

        boolean result = hashPasswordGenerator.verifyPassword(emptyPassword, dbHash);

        assertThat(result).isFalse();

    }

    @Test
    void verifyPassword_shouldWorkWithDifferentPasswordLengths() {

        String[] passwords = {
                "short",
                "mediumLengthPassword",
                "veryLongPasswordWithManyCharactersAndNumbers1234567890!@#$%^&*()",
                "p"
        };

        for (String password : passwords) {

            String dbHash = hashPasswordGenerator.generatePasswordHashSalt(password);
            boolean result = hashPasswordGenerator.verifyPassword(password, dbHash);

            assertThat(result)
                    .withFailMessage("Password verification failed for: '%s'", password)
                    .isTrue();
        }

    }

    @Test
    void verifyPassword_shouldHandleSpecialCharacters() {

        String password = "p@ssw0rd!@#$%^&*()_+{}[]:;\"'<>,.?/";
        String dbHash = hashPasswordGenerator.generatePasswordHashSalt(password);

        boolean result = hashPasswordGenerator.verifyPassword(password, dbHash);

        assertThat(result).isTrue();
    }

    @Test
    void verifyPassword_shouldHandleUnicodeCharacters() {

        String password = "пароль";
        String dbHash = hashPasswordGenerator.generatePasswordHashSalt(password);

        boolean result = hashPasswordGenerator.verifyPassword(password, dbHash);

        assertThat(result).isTrue();
    }

    private boolean isValidBase64(String str) {
        try {
            Base64.getDecoder().decode(str);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

}

