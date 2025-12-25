package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.dto.request.ResetPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.SetNewPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateCodeRequestDto;
import aston.lab.authorizationserver.service.PasswordRecoveryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class PasswordRecoveryControllerImplTest {

    @Mock
    private PasswordRecoveryService passwordRecoveryService;

    @InjectMocks
    private PasswordRecoveryControllerImpl passwordRecoveryController;

    @Test
    void resetPassword_WithValidRequest_ShouldReturnOk() {

        ResetPasswordRequestDto request = new ResetPasswordRequestDto("test@example.com");

        ResponseEntity<Void> response = passwordRecoveryController.resetPassword(request);

        assertEquals(200, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(passwordRecoveryService).resetPassword(request);
        verifyNoMoreInteractions(passwordRecoveryService);
    }

    @Test
    void resetPassword_ShouldCallServiceWithCorrectParameters() {
        ResetPasswordRequestDto request = new ResetPasswordRequestDto("user@domain.com");

        passwordRecoveryController.resetPassword(request);

        verify(passwordRecoveryService, times(1)).resetPassword(request);
    }

    @Test
    void validateCode_WithValidRequest_ShouldReturnOk() {

        ValidateCodeRequestDto request = new ValidateCodeRequestDto("test@example.com", "123456");

        ResponseEntity<Void> response = passwordRecoveryController.validateCode(request);

        assertEquals(200, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(passwordRecoveryService).validateCode(request);
        verifyNoMoreInteractions(passwordRecoveryService);
    }

    @Test
    void validateCode_ShouldCallServiceWithCorrectParameters() {

        ValidateCodeRequestDto request = new ValidateCodeRequestDto("user@domain.com", "654321");

        passwordRecoveryController.validateCode(request);

        verify(passwordRecoveryService, times(1)).validateCode(request);
    }

    @Test
    void setNewPassword_WithValidRequest_ShouldReturnOk() {

        SetNewPasswordRequestDto request = new SetNewPasswordRequestDto("test@example.com", "newPassword123", "newPassword123","1231");


        ResponseEntity<Void> response = passwordRecoveryController.setNewPassword(request);


        assertEquals(200, response.getStatusCodeValue());
        assertNull(response.getBody());
        verify(passwordRecoveryService).setNewPassword(request);
        verifyNoMoreInteractions(passwordRecoveryService);
    }

    @Test
    void setNewPassword_ShouldCallServiceWithCorrectParameters() {

        SetNewPasswordRequestDto request = new SetNewPasswordRequestDto("user@domain.com", "securePass123", "securePass123","awe1");

        passwordRecoveryController.setNewPassword(request);

        verify(passwordRecoveryService, times(1)).setNewPassword(request);
    }

}
