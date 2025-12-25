package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.config.AuthProperties;
import aston.lab.authorizationserver.constant.CustomHttpHeaders;
import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AuthSource;
import aston.lab.authorizationserver.data.model.Employee;
import aston.lab.authorizationserver.data.model.LoginAttempt;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.AccountRoleRepository;
import aston.lab.authorizationserver.data.repository.LoginAttemptRepository;
import aston.lab.authorizationserver.dto.request.LoginRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.exception.TooManyAttemptsException;
import aston.lab.authorizationserver.factory.AuthResponseFactory;
import aston.lab.authorizationserver.factory.LoginAttemptFactory;
import aston.lab.authorizationserver.notification.NotificationSender;
import aston.lab.authorizationserver.provider.JwtTokenProvider;
import aston.lab.authorizationserver.service.AuthSourceService;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.ArgumentMatchers.anyBoolean;

import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @InjectMocks
    private AuthServiceImpl authService;

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private AuthResponseFactory authResponseFactory;

    @Mock
    private LoginAttemptRepository loginAttemptRepository;

    @Mock
    private AccountRoleRepository accountRoleRepository;

    @Mock
    private NotificationSender notificationSender;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private AuthSourceService authSourceService;

    @Mock
    private AuthProperties authProperties;

    @Mock
    private HashPasswordGenerator hashPasswordGenerator;

    @Mock
    private LoginAttemptFactory loginAttemptFactory;

    private LoginRequestDto loginRequestDto;
    private Account account;
    private AuthSource authSource;

    @BeforeEach
    void setUp() {
        loginRequestDto = LoginRequestDto.builder()
                .login("testuser")
                .password("password")
                .build();

        account = Account.builder()
                .id(UUID.randomUUID())
                .login("testuser")
                .password("password")
                .status(AccountStatus.ACTIVE)
                .employee(new Employee().builder()
                        .id(UUID.randomUUID()).build())
                .build();

        authSource = AuthSource.builder()
                .deviceId(UUID.randomUUID())
                .ipAddress("127.0.0.1")
                .userAgent("Mozilla/5.0")
                .createdAt(LocalDateTime.now())
                .jti(UUID.randomUUID())
                .employee(account.getEmployee())
                .lastAuthTime(LocalDateTime.now())
                .isDeleted(false)
                .build();
    }

    @Test
    @Disabled
    void authenticate_successful() {
        when(authProperties.getMaxFailedAttempts()).thenReturn(5);
        when(accountRepository.findByLogin(any())).thenReturn(Optional.of(account));
        when(authSourceService.findOrCreateAuthSource(any(), any(), any(), any(), any())).thenReturn(authSource);
        when(loginAttemptRepository.findByAccount(any())).thenReturn(Optional.empty());
        when(loginAttemptRepository.save(any())).thenReturn(new LoginAttempt());
        when(accountRoleRepository.findByAccountAndIsDefault(any(), anyBoolean())).thenReturn(Optional.empty());

        when(jwtTokenProvider.generateAccessToken(any(), any(), any())).thenReturn("access_token");

        when(jwtTokenProvider.generateRefreshToken(any(), any())).thenReturn("refresh_token");

        AuthResponseWithTokens loginResponseDto = authService.login(
                loginRequestDto, Map.of(
                        CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                        CustomHttpHeaders.X_DEVICE_ID, String.valueOf(UUID.randomUUID()),
                        HttpHeaders.USER_AGENT, "Mozilla/5.0"
                ));

        assert loginResponseDto.getAccessToken() != null;
        assert loginResponseDto.getRefreshToken() != null;

        verify(notificationSender, never()).send(any());
    }

    @Test
    void login_invalidCredentials() {

        when(authProperties.getMaxFailedAttempts()).thenReturn(5);
        when(accountRepository.findByLogin(any())).thenReturn(Optional.of(account));
        when(authSourceService.findOrCreateAuthSource(any(), any(), any(), any(), any())).thenReturn(authSource);
        when(loginAttemptRepository.countFailedAttemptsSince(any(), any(), any())).thenReturn(0L);
        when(loginAttemptRepository.save(any())).thenReturn(null);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> authService
                        .login(loginRequestDto, Map.of(
                                        CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                                        CustomHttpHeaders.X_DEVICE_ID, String.valueOf(UUID.randomUUID()),
                                        HttpHeaders.USER_AGENT, "Mozilla/5.0"
                                )
                        ));
    }

    @Test
    void login_tooManyAttempts() {
        loginRequestDto = LoginRequestDto.builder()
                .login("testuser")
                .password("password")
                .build();
        when(authProperties.getMaxFailedAttempts()).thenReturn(4);
        when(accountRepository.findByLogin(any())).thenReturn(Optional.of(account));
        when(authSourceService.findOrCreateAuthSource(any(), any(), any(), any(), any())).thenReturn(authSource);
        when(loginAttemptRepository.countFailedAttemptsSince(any(), any(), any())).thenReturn(5L);

        Assertions.assertThrows(
                TooManyAttemptsException.class,
                () -> authService
                        .login(loginRequestDto, Map.of(
                                        CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                                        CustomHttpHeaders.X_DEVICE_ID, String.valueOf(UUID.randomUUID()),
                                        HttpHeaders.USER_AGENT, "Mozilla/5.0"
                                )
                        ));
    }

}
