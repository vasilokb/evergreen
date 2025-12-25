package aston.lab.authorizationserver.validation;

import aston.lab.authorizationserver.service.UniquePasswordService;
import aston.lab.authorizationserver.validator.UniquePasswordValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UniquePasswordValidatorTest {

    @Mock
    private UniquePasswordService uniquePasswordService;

    @InjectMocks
    private UniquePasswordValidator validator;

    @Test
    void isValid_WhenPasswordIsValid_ShouldReturnTrue() {

        String validPassword = "securePassword123";
        when(uniquePasswordService.isRevoked(validPassword)).thenReturn(true);

        boolean result = validator.isValid(validPassword, null);

        assertTrue(result);
        verify(uniquePasswordService).isRevoked(validPassword);
    }

    @Test
    void isValid_WhenPasswordIsRevoked_ShouldReturnFalse() {

        String revokedPassword = "compromisedPassword";
        when(uniquePasswordService.isRevoked(revokedPassword)).thenReturn(false);

        boolean result = validator.isValid(revokedPassword, null);

        assertFalse(result);
        verify(uniquePasswordService).isRevoked(revokedPassword);
    }

    @Test
    void isValid_WhenPasswordIsNull_ShouldReturnFalse() {

        boolean result = validator.isValid(null, null);

        assertFalse(result);
        verifyNoInteractions(uniquePasswordService);
    }

    @Test
    void isValid_WhenPasswordIsEmpty_ShouldReturnFalse() {

        boolean result = validator.isValid("", null);

        assertFalse(result);
        verifyNoInteractions(uniquePasswordService);
    }

}
