package aston.lab.authorizationserver.generator;

import aston.lab.authorizationserver.config.Argon2Properties;
import aston.lab.authorizationserver.exception.AragonHashDecodeEncodeException;
import java.security.SecureRandom;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.bouncycastle.crypto.generators.Argon2BytesGenerator;
import org.bouncycastle.crypto.params.Argon2Parameters;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class HashPasswordGenerator {

    private final Argon2Properties argon2Properties;

    public String generatePasswordHashSalt(String password) {
        // Генерация соли
        byte[] salt = generateSalt();

        // Хеширование пароля
        byte[] hash = hashPassword(password.toCharArray(), salt);

        // Форматирование в строку БД
        return String.format("%s$%s",
                Base64.getEncoder().withoutPadding().encodeToString(salt),
                Base64.getEncoder().withoutPadding().encodeToString(hash));
    }

    public boolean verifyPassword(String password, String dbHash) {
        try {
            // Разбиваем строку на компоненты
            String[] parts = dbHash.split("\\$");
            if (parts.length != 2) {
                throw new AragonHashDecodeEncodeException("Неверный формат хеша: ожидается 2 частей");
            }

            // Парсим параметры
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] originalHash = Base64.getDecoder().decode(parts[1]);

            // Генерация хеша для проверки
            byte[] testHash = hashPassword(password.toCharArray(), salt);

            // Сравнение с оригинальным хешем
            return constantTimeArrayCompare(originalHash, testHash);

        } catch (Exception e) {
            throw new AragonHashDecodeEncodeException("Ошибка при верификации пароля: " + e.getMessage());
        }
    }

    private byte[] generateSalt() {
        byte[] salt = new byte[argon2Properties.getSaltLength()];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private byte[] hashPassword(char[] password, byte[] salt) {
        Argon2Parameters.Builder builder = new Argon2Parameters.Builder(argon2Properties.getArgonType())
                .withSalt(salt)
                .withMemoryAsKB(argon2Properties.getMemory())
                .withIterations(argon2Properties.getIterations())
                .withParallelism(argon2Properties.getParallelism());

        Argon2BytesGenerator generator = new Argon2BytesGenerator();
        generator.init(builder.build());

        byte[] hash = new byte[argon2Properties.getHashLength()];
        generator.generateBytes(password, hash);
        return hash;
    }

    private boolean constantTimeArrayCompare(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        int result = 0;
        for (int i = 0; i < a.length; i++) {
            result |= a[i] ^ b[i];
        }
        return result == 0;
    }

}

