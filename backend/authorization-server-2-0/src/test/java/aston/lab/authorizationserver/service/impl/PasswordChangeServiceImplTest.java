package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.OldPassword;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordByAdminRequestDto;
import aston.lab.authorizationserver.dto.request.ChangeEmployeePasswordRequestDto;
import aston.lab.authorizationserver.dto.response.ChangeEmployeePasswordByAdminResponseDto;
import aston.lab.authorizationserver.exception.PasswordUsedEarlierException;
import aston.lab.authorizationserver.factory.NotificationMessageFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.notification.NotificationSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PasswordChangeServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private HashPasswordGenerator hashPasswordGenerator;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private NotificationMessageFactory notificationMessageFactory;

    @Mock
    private RevokedTokenServiceImpl revokedTokenService;

    @InjectMocks
    private PasswordChangeServiceImpl passwordChangeService;

    private UUID employeeId;
    private Account account;
    private ChangeEmployeePasswordRequestDto changePasswordRequest;
    private ChangeEmployeePasswordByAdminRequestDto changePasswordByAdminRequest;

    @BeforeEach
    void setUp() {
        employeeId = UUID.randomUUID();

        account = Account.builder()
                .id(UUID.randomUUID())
                .employeeId(employeeId)
                .login("test@example.com")
                .password("oldHashedPassword")
                .oldPasswords(new ArrayList<>())
                .build();

        changePasswordRequest = new ChangeEmployeePasswordRequestDto("newPassword123", "newPassword123");
        changePasswordByAdminRequest = new ChangeEmployeePasswordByAdminRequestDto("newAdminPassword123","newAdminPassword123");
    }

    @Test
    @DisplayName("Успешная смена пароля сотрудником")
    void changeEmployeePassword_ShouldChangePasswordSuccessfully() {

        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(account));
        when(hashPasswordGenerator.generatePasswordHashSalt("newPassword123")).thenReturn("newHashedPassword");

        passwordChangeService.changeEmployeePassword(employeeId, changePasswordRequest);

        verify(accountRepository).findByEmployeeId(employeeId);
        verify(hashPasswordGenerator).generatePasswordHashSalt("newPassword123");

        assertEquals("newHashedPassword", account.getPassword());
        verify(accountRepository).save(account);
        verify(revokedTokenService).revokeToken(employeeId);
    }

    @Test
    @DisplayName("Смена пароля сотрудником - аккаунт не найден")
    void changeEmployeePassword_WhenAccountNotFound_ShouldThrowException() {

        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> passwordChangeService.changeEmployeePassword(employeeId, changePasswordRequest));

        assertEquals("Аккаунт с таким employee_id не найден", exception.getMessage());

        verify(accountRepository, never()).save(any());
        verify(revokedTokenService, never()).revokeToken(any());
        verify(notificationSender, never()).send(any());
    }

    @Test
    @DisplayName("Смена пароля сотрудником - пароль использовался ранее")
    void changeEmployeePassword_WhenPasswordUsedEarlier_ShouldThrowException() {

        List<OldPassword> oldPasswords = createOldPasswords(6);
        account.setOldPasswords(oldPasswords);

        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(account));
        when(hashPasswordGenerator.verifyPassword(eq("newPassword123"), any()))
                .thenReturn(true);

        assertThrows(PasswordUsedEarlierException.class,
                () -> passwordChangeService.changeEmployeePassword(employeeId, changePasswordRequest));

        verify(accountRepository, never()).save(any());
        verify(revokedTokenService, never()).revokeToken(any());
        verify(notificationSender, never()).send(any());
    }

    @Test
    @DisplayName("Проверка старых паролей - ограничение до 5 последних паролей")
    void checkOldPassword_ShouldCheckOnlyLast5Passwords() {

        List<OldPassword> oldPasswords = createOldPasswords(10);
        account.setOldPasswords(oldPasswords);

        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(account));

        when(hashPasswordGenerator.verifyPassword(eq("newPassword123"), any()))
                .thenAnswer(invocation -> {
                    String oldPassword = invocation.getArgument(1);
                    return oldPassword.equals("oldHashedPassword6");
                });
        when(hashPasswordGenerator.generatePasswordHashSalt("newPassword123")).thenReturn("newHashedPassword");

        assertDoesNotThrow(() ->
                passwordChangeService.changeEmployeePassword(employeeId, changePasswordRequest));

        verify(accountRepository).save(account);
    }

    @Test
    @DisplayName("Успешная смена пароля администратором")
    void changeEmployeePasswordByAdmin_ShouldChangePasswordSuccessfully() {
        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(account));
        when(hashPasswordGenerator.generatePasswordHashSalt("newAdminPassword123"))
                .thenReturn("newHashedAdminPassword");

        ChangeEmployeePasswordByAdminResponseDto response =
                passwordChangeService.changeEmployeePasswordByAdmin(employeeId, changePasswordByAdminRequest);

        assertNotNull(response);
        assertEquals(employeeId, response.employeeId());
        assertEquals("Пароль успешно изменен", response.message());

        verify(accountRepository).findByEmployeeId(employeeId);
        verify(hashPasswordGenerator).generatePasswordHashSalt("newAdminPassword123");
        assertEquals("newHashedAdminPassword", account.getPassword());
        verify(accountRepository).save(account);
        verify(revokedTokenService).revokeToken(employeeId);
    }

    @Test
    @DisplayName("Проверка хэширования пароля вызывается с правильными параметрами")
    void changeEmployeePassword_ShouldCallHashGeneratorWithCorrectPassword() {

        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(account));
        when(hashPasswordGenerator.generatePasswordHashSalt("newPassword123")).thenReturn("hashedPassword");

        passwordChangeService.changeEmployeePassword(employeeId, changePasswordRequest);

        verify(hashPasswordGenerator).generatePasswordHashSalt("newPassword123");
    }

    @Test
    @DisplayName("Смена пароля без старых паролей")
    void changeEmployeePassword_WhenNoOldPasswords_ShouldProceedSuccessfully() {

        account.setOldPasswords(new ArrayList<>());

        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(account));
        when(hashPasswordGenerator.generatePasswordHashSalt("newPassword123")).thenReturn("newHashedPassword");

        assertDoesNotThrow(() ->
                passwordChangeService.changeEmployeePassword(employeeId, changePasswordRequest));

        verify(accountRepository).save(account);
    }

    @Test
    @DisplayName("Смена пароля - проверка что confirmPassword не используется в бизнес-логике")
    void changeEmployeePassword_ConfirmPasswordShouldNotBeUsedInBusinessLogic() {

        ChangeEmployeePasswordRequestDto requestWithDifferentPasswords =
                new ChangeEmployeePasswordRequestDto("newPassword123", "differentPassword");

        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.of(account));
        when(hashPasswordGenerator.generatePasswordHashSalt("newPassword123")).thenReturn("newHashedPassword");

        assertDoesNotThrow(() ->
                passwordChangeService.changeEmployeePassword(employeeId, requestWithDifferentPasswords));

        verify(hashPasswordGenerator).generatePasswordHashSalt("newPassword123");
        verify(hashPasswordGenerator, never()).generatePasswordHashSalt("differentPassword");
    }

    private List<OldPassword> createOldPasswords(int count) {
        List<OldPassword> oldPasswords = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            OldPassword oldPassword = new OldPassword();
            oldPassword.setPassword("oldHashedPassword" + i);
            oldPassword.setCreatedAt(LocalDateTime.now().minusDays(i));
            oldPasswords.add(oldPassword);
        }
        return oldPasswords;
    }

}