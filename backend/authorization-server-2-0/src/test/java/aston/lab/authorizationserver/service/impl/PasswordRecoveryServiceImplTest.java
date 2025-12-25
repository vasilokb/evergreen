package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.dto.request.ResetPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.SetNewPasswordRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateCodeRequestDto;
import aston.lab.authorizationserver.exception.ResetCodeIncorrectException;
import aston.lab.authorizationserver.factory.NotificationMessageFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.generator.ResetCodeGenerator;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.service.ResetCodeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class PasswordRecoveryServiceImplTest {

    @Mock
    private ResetCodeService resetCodeService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ResetCodeGenerator resetCodeGenerator;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private NotificationMessageFactory notificationMessageFactory;

    @Mock
    private HashPasswordGenerator hashPasswordGenerator;

    @InjectMocks
    private PasswordRecoveryServiceImpl passwordRecoveryService;

    private String email;
    private String resetCode;
    private String newPassword;

    @BeforeEach
    void setUp() {
        email = "test@example.com";
        resetCode = "123456";
        newPassword = "newPassword123";
    }

    @Test
    @DisplayName("Успешный запрос сброса пароля")
    void resetPassword_ShouldGenerateAndSendResetCode() {

        ResetPasswordRequestDto requestDto = new ResetPasswordRequestDto(email);
        when(accountRepository.existsByLogin(email)).thenReturn(true);
        when(resetCodeGenerator.generate()).thenReturn(resetCode);

        passwordRecoveryService.resetPassword(requestDto);

        verify(accountRepository).existsByLogin(email);
        verify(resetCodeGenerator).generate();
        verify(resetCodeService).saveResetCode(email, resetCode);
        verify(notificationMessageFactory).createPasswordResetMessage(email, resetCode);
    }

    @Test
    @DisplayName("Запрос сброса пароля - аккаунт не найден")
    void resetPassword_WhenAccountNotFound_ShouldThrowException() {

        ResetPasswordRequestDto requestDto = new ResetPasswordRequestDto(email);
        when(accountRepository.existsByLogin(email)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> passwordRecoveryService.resetPassword(requestDto));

        assertEquals("Аккаунт с таким email не найден", exception.getMessage());

        verify(resetCodeGenerator, never()).generate();
        verify(resetCodeService, never()).saveResetCode(any(), any());
        verify(notificationSender, never()).send(any());
    }

    @Test
    @DisplayName("Успешная валидация кода")
    void validateCode_WhenCodeIsValid_ShouldNotThrowException() {

        ValidateCodeRequestDto requestDto = new ValidateCodeRequestDto(email, resetCode);
        when(resetCodeService.existResetCode(email, resetCode)).thenReturn(true);


        assertDoesNotThrow(() -> passwordRecoveryService.validateCode(requestDto));

        verify(resetCodeService).existResetCode(email, resetCode);
    }

    @Test
    @DisplayName("Валидация кода - неверный код")
    void validateCode_WhenCodeIsInvalid_ShouldThrowException() {

        ValidateCodeRequestDto requestDto = new ValidateCodeRequestDto(email, resetCode);
        when(resetCodeService.existResetCode(email, resetCode)).thenReturn(false);

        assertThrows(ResetCodeIncorrectException.class,
                () -> passwordRecoveryService.validateCode(requestDto));

        verify(resetCodeService).existResetCode(email, resetCode);
    }

    @Test
    @DisplayName("Установка нового пароля - неверный код")
    void setNewPassword_WhenCodeIsInvalid_ShouldThrowException() {

        SetNewPasswordRequestDto requestDto = new SetNewPasswordRequestDto(email, resetCode, newPassword,resetCode);
        when(resetCodeService.existResetCode(email, resetCode)).thenReturn(false);

        assertThrows(ResetCodeIncorrectException.class,
                () -> passwordRecoveryService.setNewPassword(requestDto));

        verify(resetCodeService).existResetCode(email, resetCode);
        verify(hashPasswordGenerator, never()).generatePasswordHashSalt(any());
        verify(accountRepository, never()).findByLogin(any());
        verify(accountRepository, never()).updatePassword(any(), any());
        verify(resetCodeService, never()).deleteResetCode(any(), any());
    }

    @Test
    @DisplayName("Методы с null параметрами - должны бросать исключения")
    void methods_WithNullParameters_ShouldThrowExceptions() {
        // When & Then
        assertThrows(NullPointerException.class,
                () -> passwordRecoveryService.resetPassword(null));

        assertThrows(NullPointerException.class,
                () -> passwordRecoveryService.validateCode(null));

        assertThrows(NullPointerException.class,
                () -> passwordRecoveryService.setNewPassword(null));
    }

    @Test
    @DisplayName("Проверка кода - вызов правильного сервиса")
    void validateCode_ShouldCallResetCodeServiceWithCorrectParameters() {

        ValidateCodeRequestDto requestDto = new ValidateCodeRequestDto(email, resetCode);
        when(resetCodeService.existResetCode(email, resetCode)).thenReturn(true);

        passwordRecoveryService.validateCode(requestDto);

        verify(resetCodeService).existResetCode(email, resetCode);
    }

}