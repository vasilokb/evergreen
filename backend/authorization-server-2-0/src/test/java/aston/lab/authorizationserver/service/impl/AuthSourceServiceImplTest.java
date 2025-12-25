package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AuthSource;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.AuthSourceRepository;
import aston.lab.authorizationserver.exception.AccountNotFoundException;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.notification.message.direct.NewAuthDeviceIdMessage;
import aston.lab.authorizationserver.notification.message.direct.NewAuthIpMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthSourceServiceImplTest {

    @Mock
    private AuthSourceRepository authSourceRepository;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AuthSourceServiceImpl authSourceService;

    private UUID accountId;
    private UUID employeeId;
    private UUID deviceId;
    private UUID jti;
    private Account account;
    private AuthSource existingAuthSource;
    private String ipAddress;
    private String userAgent;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        employeeId = UUID.randomUUID();
        deviceId = UUID.randomUUID();
        jti = UUID.randomUUID();
        ipAddress = "192.128.1.1";
        userAgent = "Mozilla/5.0 Test Browser";

        account = Account.builder()
                .id(accountId)
                .employeeId(employeeId)
                .login("test@example.com")
                .build();

        existingAuthSource = AuthSource.builder()
                .id(accountId)
                .deviceId(deviceId)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .jti(UUID.randomUUID()) // старый jti
                .account(account)
                .lastAuthTime(LocalDateTime.now().minusDays(1))
                .isDeleted(false)
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();
    }

    @Test
    @DisplayName("Успешное обновление существующего источника аутентификации")
    void findOrCreateAuthSource_WhenExists_ShouldUpdateAndReturn() {

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(authSourceRepository.findByIpAddressAndDeviceIdAndAccountId(ipAddress, deviceId, accountId))
                .thenReturn(Optional.of(existingAuthSource));
        when(authSourceRepository.save(existingAuthSource)).thenReturn(existingAuthSource);

        AuthSource result = authSourceService.findOrCreateAuthSource(ipAddress, deviceId, userAgent, jti, accountId);

        assertNotNull(result);
        assertEquals(existingAuthSource, result);
        assertEquals(jti, result.getJti());
        assertTrue(result.getLastAuthTime().isAfter(LocalDateTime.now().minusMinutes(1)));

        verify(authSourceRepository).save(existingAuthSource);
        verify(notificationSender, never()).send(any(NewAuthDeviceIdMessage.class));
        verify(notificationSender, never()).send(any(NewAuthIpMessage.class));
    }

    @Test
    @DisplayName("Создание нового источника аутентификации - новый IP")
    void findOrCreateAuthSource_WhenNewIp_ShouldCreateAndSendNotification() {

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(authSourceRepository.findByIpAddressAndDeviceIdAndAccountId(ipAddress, deviceId, accountId))
                .thenReturn(Optional.empty());
        when(authSourceRepository.existsByDeviceId(deviceId)).thenReturn(true);
        when(authSourceRepository.existsByIpAddress(ipAddress)).thenReturn(false);

        AuthSource newAuthSource = AuthSource.builder()
                .deviceId(deviceId)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .jti(jti)
                .account(account)
                .lastAuthTime(LocalDateTime.now())
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        when(authSourceRepository.save(any(AuthSource.class))).thenReturn(newAuthSource);

        AuthSource result = authSourceService.findOrCreateAuthSource(ipAddress, deviceId, userAgent, jti, accountId);

        assertNotNull(result);
        assertEquals(newAuthSource, result);

        ArgumentCaptor<NewAuthIpMessage> notificationCaptor = ArgumentCaptor.forClass(NewAuthIpMessage.class);

        verify(notificationSender).send(notificationCaptor.capture());
        verify(authSourceRepository).save(any(AuthSource.class));
    }

    @Test
    @DisplayName("Создание нового источника аутентификации - не новое устройство и не новый IP")
    void findOrCreateAuthSource_WhenNotNewDeviceAndNotNewIp_ShouldCreateWithoutNotification() {

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(authSourceRepository.findByIpAddressAndDeviceIdAndAccountId(ipAddress, deviceId, accountId))
                .thenReturn(Optional.empty());
        when(authSourceRepository.existsByDeviceId(deviceId)).thenReturn(true);
        when(authSourceRepository.existsByIpAddress(ipAddress)).thenReturn(true);

        AuthSource newAuthSource = AuthSource.builder()
                .deviceId(deviceId)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .jti(jti)
                .account(account)
                .lastAuthTime(LocalDateTime.now())
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        when(authSourceRepository.save(any(AuthSource.class))).thenReturn(newAuthSource);

        AuthSource result = authSourceService.findOrCreateAuthSource(ipAddress, deviceId, userAgent, jti, accountId);

        assertNotNull(result);
        assertEquals(newAuthSource, result);

        verify(notificationSender, never()).send(any(NewAuthDeviceIdMessage.class));
        verify(notificationSender, never()).send(any(NewAuthIpMessage.class));
        verify(authSourceRepository).save(any(AuthSource.class));
    }

    @Test
    @DisplayName("Поиск или создание источника аутентификации - аккаунт не найден")
    void findOrCreateAuthSource_WhenAccountNotFound_ShouldThrowException() {

        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        AccountNotFoundException exception = assertThrows(AccountNotFoundException.class,
                () -> authSourceService.findOrCreateAuthSource(ipAddress, deviceId, userAgent, jti, accountId));

        assertEquals("Аккаунт с таким ID не найден", exception.getMessage());

        verify(authSourceRepository, never()).findByIpAddressAndDeviceIdAndAccountId(any(), any(), any());
        verify(authSourceRepository, never()).save(any(AuthSource.class));
        verify(notificationSender, never()).send(any());
    }

    @Test
    @DisplayName("Успешное получение источников аутентификации по employeeId")
    void findByEmployeeId_ShouldReturnAuthSources() {

        List<AuthSource> expectedAuthSources = List.of(existingAuthSource);
        when(authSourceRepository.findByAccount_EmployeeId(employeeId)).thenReturn(expectedAuthSources);

        List<AuthSource> result = authSourceService.findByEmployeeId(employeeId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(existingAuthSource, result.get(0));
        verify(authSourceRepository).findByAccount_EmployeeId(employeeId);
    }

    @Test
    @DisplayName("Получение источников аутентификации по employeeId - пустой результат")
    void findByEmployeeId_WhenNoAuthSources_ShouldReturnEmptyList() {

        when(authSourceRepository.findByAccount_EmployeeId(employeeId)).thenReturn(List.of());

        List<AuthSource> result = authSourceService.findByEmployeeId(employeeId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(authSourceRepository).findByAccount_EmployeeId(employeeId);
    }

    @Test
    @DisplayName("Создание AuthSource - проверка всех полей")
    void createAuthSource_ShouldSetAllFieldsCorrectly() {

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(authSourceRepository.findByIpAddressAndDeviceIdAndAccountId(ipAddress, deviceId, accountId))
                .thenReturn(Optional.empty());
        when(authSourceRepository.existsByDeviceId(deviceId)).thenReturn(true);
        when(authSourceRepository.existsByIpAddress(ipAddress)).thenReturn(true);

        ArgumentCaptor<AuthSource> authSourceCaptor = ArgumentCaptor.forClass(AuthSource.class);
        when(authSourceRepository.save(authSourceCaptor.capture())).thenReturn(existingAuthSource);

        authSourceService.findOrCreateAuthSource(ipAddress, deviceId, userAgent, jti, accountId);

        AuthSource capturedAuthSource = authSourceCaptor.getValue();
        assertNotNull(capturedAuthSource);
        assertEquals(deviceId, capturedAuthSource.getDeviceId());
        assertEquals(ipAddress, capturedAuthSource.getIpAddress());
        assertEquals(userAgent, capturedAuthSource.getUserAgent());
        assertEquals(jti, capturedAuthSource.getJti());
        assertEquals(account, capturedAuthSource.getAccount());
        assertFalse(capturedAuthSource.isDeleted());
        assertNotNull(capturedAuthSource.getLastAuthTime());
        assertNotNull(capturedAuthSource.getCreatedAt());
    }

    @Test
    @DisplayName("Приоритет уведомлений - новое устройство имеет приоритет над новым IP")
    void findOrCreateAuthSource_WhenBothNewDeviceAndNewIp_ShouldSendOnlyDeviceNotification() {

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(authSourceRepository.findByIpAddressAndDeviceIdAndAccountId(ipAddress, deviceId, accountId))
                .thenReturn(Optional.empty());
        when(authSourceRepository.existsByDeviceId(deviceId)).thenReturn(false);

        AuthSource newAuthSource = AuthSource.builder()
                .deviceId(deviceId)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .jti(jti)
                .account(account)
                .lastAuthTime(LocalDateTime.now())
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .build();

        when(authSourceRepository.save(any(AuthSource.class))).thenReturn(newAuthSource);

        AuthSource result = authSourceService.findOrCreateAuthSource(ipAddress, deviceId, userAgent, jti, accountId);

        assertNotNull(result);

        verify(notificationSender).send(any(NewAuthDeviceIdMessage.class));
        verify(notificationSender, never()).send(any(NewAuthIpMessage.class));
        verify(authSourceRepository, never()).existsByIpAddress(ipAddress);
    }

    @Test
    @DisplayName("Обновление времени последней аутентификации")
    void findOrCreateAuthSource_WhenUpdatingExisting_ShouldUpdateLastAuthTime() {

        LocalDateTime oldLastAuthTime = LocalDateTime.now().minusDays(1);
        existingAuthSource.setLastAuthTime(oldLastAuthTime);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(authSourceRepository.findByIpAddressAndDeviceIdAndAccountId(ipAddress, deviceId, accountId))
                .thenReturn(Optional.of(existingAuthSource));
        when(authSourceRepository.save(existingAuthSource)).thenReturn(existingAuthSource);

        AuthSource result = authSourceService.findOrCreateAuthSource(ipAddress, deviceId, userAgent, jti, accountId);

        assertNotNull(result);
        assertTrue(result.getLastAuthTime().isAfter(oldLastAuthTime));
        assertTrue(result.getLastAuthTime().isBefore(LocalDateTime.now().plusSeconds(1)));
    }
}