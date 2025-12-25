package aston.lab.authorizationserver.generator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PasswordGeneratorTest {

    private PasswordGenerator passwordGenerator;

    @BeforeEach
    void setUp() {
        passwordGenerator = new PasswordGenerator();
    }

    @Test
    public void testPasswordNotNullOrEmpty() {
        String password = passwordGenerator.generate();
        assertNotNull(password, "Сгенерированный пароль не должен быть null");
        assertFalse(password.isEmpty(), "Пароль не должен быть пустым");
    }

    @Test
    public void testPasswordContainsUpperCase() {
        String password = passwordGenerator.generate();
        boolean containsUpper = password.chars().anyMatch(Character::isUpperCase);
        assertTrue(containsUpper, "Пароль должен содержать хотя бы одну заглавную букву");
    }

    @Test
    public void testPasswordContainsLowerCase() {
        String password = passwordGenerator.generate();
        boolean containsLower = password.chars().anyMatch(Character::isLowerCase);
        assertTrue(containsLower, "Пароль должен содержать хотя бы одну строчную букву");
    }

    @Test
    public void testPasswordContainsDigit() {
        String password = passwordGenerator.generate();
        boolean containsDigit = password.chars().anyMatch(Character::isDigit);
        assertTrue(containsDigit, "Пароль должен содержать хотя бы одну цифру");
    }

    @Test
    public void testMultipleGenerationsAreDifferent() {
        String password1 = passwordGenerator.generate();
        String password2 = passwordGenerator.generate();
        assertNotEquals(password1, password2, "Два последовательных пароля должны отличаться");
    }

}
