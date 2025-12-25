package aston.lab.authorizationserver.generator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class NumericResetCodeGeneratorTest {

    private ResetCodeGenerator resetCodeGenerator;
    private final int resetCodeLength = 6;

    @BeforeEach
    void setUp() {
        resetCodeGenerator = new ResetCodeGenerator(new NumericResetCodeGenerationStrategy(), resetCodeLength);
    }

    @Test
    public void testResetCodeNotNullOrEmpty() {
        String resetCode = resetCodeGenerator.generate();
        assertNotNull(resetCode, "Сгенерированный код не должен быть null");
        assertFalse(resetCode.isEmpty(), "Код не должен быть пустым");
    }

    @Test
    void testGenerateCallsStrategyWithCorrectLength() {
        String resetCode = resetCodeGenerator.generate();

        assertEquals(resetCode.length(), resetCodeLength);
    }

}
