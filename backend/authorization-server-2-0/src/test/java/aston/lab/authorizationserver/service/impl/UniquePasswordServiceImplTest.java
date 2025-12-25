package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.OldPassword;
import aston.lab.authorizationserver.data.repository.OldPasswordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UniquePasswordServiceImplTest {

    @Mock
    private OldPasswordRepository oldPasswordRepository;

    @InjectMocks
    private UniquePasswordServiceImpl uniquePasswordService;

    private String newPassword;

    @BeforeEach
    void setUp() {
        newPassword = "newSecurePassword123!";
    }

    @Test
    @DisplayName("Пароль уникален - не найден в старых паролях")
    void isRevoked_WhenPasswordIsUnique_ShouldReturnTrue() {

        when(oldPasswordRepository.findAllByPassword(newPassword)).thenReturn(Collections.emptyList());

        boolean result = uniquePasswordService.isRevoked(newPassword);

        assertTrue(result);
        verify(oldPasswordRepository).findAllByPassword(newPassword);
    }

    @Test
    @DisplayName("Пароль не уникален - найден в старых паролях")
    void isRevoked_WhenPasswordIsNotUnique_ShouldReturnFalse() {

        OldPassword oldPassword = new OldPassword();
        oldPassword.setPassword(newPassword);

        when(oldPasswordRepository.findAllByPassword(newPassword)).thenReturn(List.of(oldPassword));

        boolean result = uniquePasswordService.isRevoked(newPassword);

        assertFalse(result);
        verify(oldPasswordRepository).findAllByPassword(newPassword);
    }

    @Test
    @DisplayName("Пароль не уникален - несколько найденных старых паролей")
    void isRevoked_WhenMultipleOldPasswordsFound_ShouldReturnFalse() {

        OldPassword oldPassword1 = new OldPassword();
        oldPassword1.setPassword(newPassword);

        OldPassword oldPassword2 = new OldPassword();
        oldPassword2.setPassword(newPassword);

        when(oldPasswordRepository.findAllByPassword(newPassword)).thenReturn(List.of(oldPassword1, oldPassword2));

        boolean result = uniquePasswordService.isRevoked(newPassword);

        assertFalse(result);
        verify(oldPasswordRepository).findAllByPassword(newPassword);
    }

    @Test
    @DisplayName("Проверка уникальности с пустым паролем")
    void isRevoked_WithEmptyPassword_ShouldCheckRepository() {

        String emptyPassword = "";
        when(oldPasswordRepository.findAllByPassword(emptyPassword)).thenReturn(Collections.emptyList());

        boolean result = uniquePasswordService.isRevoked(emptyPassword);

        assertTrue(result);
        verify(oldPasswordRepository).findAllByPassword(emptyPassword);
    }

    @Test
    @DisplayName("Проверка уникальности с паролем из пробелов")
    void isRevoked_WithWhitespacePassword_ShouldCheckRepository() {

        String whitespacePassword = "   ";
        when(oldPasswordRepository.findAllByPassword(whitespacePassword)).thenReturn(Collections.emptyList());

        boolean result = uniquePasswordService.isRevoked(whitespacePassword);

        assertTrue(result);
        verify(oldPasswordRepository).findAllByPassword(whitespacePassword);
    }

    @Test
    @DisplayName("Проверка уникальности разных паролей")
    void isRevoked_WithDifferentPasswords_ShouldCallRepositoryWithCorrectParameters() {

        String password1 = "password1";
        String password2 = "password2";

        when(oldPasswordRepository.findAllByPassword(password1)).thenReturn(Collections.emptyList());
        when(oldPasswordRepository.findAllByPassword(password2)).thenReturn(List.of(new OldPassword()));

        boolean result1 = uniquePasswordService.isRevoked(password1);
        boolean result2 = uniquePasswordService.isRevoked(password2);

        assertTrue(result1);
        assertFalse(result2);

        verify(oldPasswordRepository).findAllByPassword(password1);
        verify(oldPasswordRepository).findAllByPassword(password2);
    }

    @Test
    @DisplayName("Проверка уникальности - очень длинный пароль")
    void isRevoked_WithVeryLongPassword_ShouldCheckRepository() {

        String longPassword = "a".repeat(1000); // Очень длинный пароль
        when(oldPasswordRepository.findAllByPassword(longPassword)).thenReturn(Collections.emptyList());

        boolean result = uniquePasswordService.isRevoked(longPassword);

        assertTrue(result);
        verify(oldPasswordRepository).findAllByPassword(longPassword);
    }

    @Test
    @DisplayName("Проверка уникальности - пароль со специальными символами")
    void isRevoked_WithSpecialCharacters_ShouldCheckRepository() {

        String specialPassword = "p@ssw0rd!№;%:?*()";
        when(oldPasswordRepository.findAllByPassword(specialPassword)).thenReturn(List.of(new OldPassword()));

        boolean result = uniquePasswordService.isRevoked(specialPassword);

        assertFalse(result);
        verify(oldPasswordRepository).findAllByPassword(specialPassword);
    }

    @Test
    @DisplayName("Многократная проверка одного пароля")
    void isRevoked_MultipleCallsForSamePassword_ShouldCallRepositoryEachTime() {

        when(oldPasswordRepository.findAllByPassword(newPassword))
                .thenReturn(Collections.emptyList())
                .thenReturn(List.of(new OldPassword()));

        boolean firstResult = uniquePasswordService.isRevoked(newPassword);
        boolean secondResult = uniquePasswordService.isRevoked(newPassword);

        assertTrue(firstResult);
        assertFalse(secondResult);

        verify(oldPasswordRepository, times(2)).findAllByPassword(newPassword);
    }

    @Test
    @DisplayName("Логика именования метода - isRevoked возвращает true для уникальных паролей")
    void isRevoked_NamingLogic_TrueMeansPasswordIsUnique() {

        String uniquePassword = "uniquePassword123";
        String nonUniquePassword = "oldPassword123";

        when(oldPasswordRepository.findAllByPassword(uniquePassword)).thenReturn(Collections.emptyList());
        when(oldPasswordRepository.findAllByPassword(nonUniquePassword)).thenReturn(List.of(new OldPassword()));

        boolean uniqueResult = uniquePasswordService.isRevoked(uniquePassword);
        boolean nonUniqueResult = uniquePasswordService.isRevoked(nonUniquePassword);

        assertTrue(uniqueResult, "Уникальный пароль должен возвращать true");
        assertFalse(nonUniqueResult, "Неуникальный пароль должен возвращать false");
    }

}
