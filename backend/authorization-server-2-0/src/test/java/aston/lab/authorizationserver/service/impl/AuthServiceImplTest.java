package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.config.AuthProperties;
import aston.lab.authorizationserver.constant.CustomHttpHeaders;
import aston.lab.authorizationserver.data.constant.AccountStatus;
import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.model.AuthSource;
import aston.lab.authorizationserver.data.model.LoginAttempt;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.data.repository.LoginAttemptRepository;
import aston.lab.authorizationserver.dto.request.LoginRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.LogoutResponseDto;
import aston.lab.authorizationserver.exception.AccountBlockedException;
import aston.lab.authorizationserver.exception.TooManyAttemptsException;
import aston.lab.authorizationserver.factory.AuthResponseFactory;
import aston.lab.authorizationserver.factory.LoginAttemptFactory;
import aston.lab.authorizationserver.generator.HashPasswordGenerator;
import aston.lab.authorizationserver.service.AuthSourceService;
import aston.lab.authorizationserver.service.RevokedTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @InjectMocks
    private AuthServiceImpl authService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private LoginAttemptRepository loginAttemptRepository;

    @Mock
    private AuthSourceService authSourceService;

    @Mock
    private AuthProperties authProperties;

    @Mock
    private HashPasswordGenerator hashPasswordGenerator;

    @Mock
    private AuthResponseFactory authResponseFactory;

    @Mock
    private LoginAttemptFactory loginAttemptFactory;

    @Mock
    private RevokedTokenService revokedTokenService;
    private LoginRequestDto loginRequestDto;
    private Account account;
    private AuthSource authSource;
    private Map<String, String> headers;


    @BeforeEach
    void setUp() {
        UUID jti = UUID.randomUUID();
        loginRequestDto = LoginRequestDto.builder()
                .login("testuser")
                .password("password")
                .build();

        account = Account.builder()
                .id(UUID.randomUUID())
                .login("testuser")
                .password("password")
                .status(AccountStatus.ACTIVE)
                .employeeId(UUID.randomUUID())
                .build();

        authSource = AuthSource.builder()
                .deviceId(UUID.randomUUID())
                .ipAddress("127.0.0.1")
                .userAgent("Mozilla/5.0")
                .createdAt(LocalDateTime.now())
                .jti(UUID.randomUUID())
                .account(account)
                .lastAuthTime(LocalDateTime.now())
                .isDeleted(false)
                .build();

        headers = Map.of(
                CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                CustomHttpHeaders.X_DEVICE_ID, UUID.randomUUID().toString(),
                HttpHeaders.USER_AGENT, "Mozilla/5.0"
        );
    }

    @Test
    void login_shouldThrowExceptionWhenAccountNotFound() {

        when(accountRepository.findByLogin("testuser")).thenReturn(Optional.empty());


        assertThatThrownBy(() -> authService.login(loginRequestDto, headers))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Неверный логин или пароль");

        verifyNoInteractions(authSourceService, loginAttemptRepository, hashPasswordGenerator);
    }

    @Test
    void login_shouldThrowExceptionWhenAccountBlocked() {

        account.setStatus(AccountStatus.BLOCKED);
        when(accountRepository.findByLogin("testuser")).thenReturn(Optional.of(account));


        assertThatThrownBy(() -> authService.login(loginRequestDto, headers))
                .isInstanceOf(AccountBlockedException.class);

        verifyNoInteractions(authSourceService, loginAttemptRepository, hashPasswordGenerator);
    }

    @Test
    void login_shouldThrowExceptionWhenTooManyFailedAttempts() {

        when(accountRepository.findByLogin("testuser")).thenReturn(Optional.of(account));
        when(authProperties.getFailedAttemptsLifetime()).thenReturn(30);
        when(authProperties.getMaxFailedAttempts()).thenReturn(5);
        when(loginAttemptRepository.countFailedAttemptsSince(any(), any(), any())).thenReturn(5L);
        when(authSourceService.findOrCreateAuthSource(any(), any(), any(), any(), any())).thenReturn(authSource);


        assertThatThrownBy(() -> authService.login(loginRequestDto, headers))
                .isInstanceOf(TooManyAttemptsException.class);

        verify(hashPasswordGenerator, never()).verifyPassword(any(), any());
        verify(loginAttemptRepository, never()).save(any());
    }

    @Test
    void logout_shouldHandleNullTokenId() {
        
        LogoutResponseDto result = authService.logout(null);

        assertThat(result).isNotNull();
        assertThat(result.timestamp()).isNotBlank();
        verify(revokedTokenService).revokeToken(null);
    }

    @Test
    void login_shouldReturnAuthResponseWhenCredentialsAreValid() {

        when(accountRepository.findByLogin("testuser")).thenReturn(Optional.of(account));
        when(authProperties.getFailedAttemptsLifetime()).thenReturn(30);
        when(authProperties.getMaxFailedAttempts()).thenReturn(5);
        when(loginAttemptRepository.countFailedAttemptsSince(any(), any(), any())).thenReturn(0L);
        when(authSourceService.findOrCreateAuthSource(any(), any(), any(), any(), any())).thenReturn(authSource);
        when(hashPasswordGenerator.verifyPassword("password", "password")).thenReturn(true);

        AuthResponseWithTokens expectedResponse = AuthResponseWithTokens.builder()
                .accessToken("access-token")
                .refreshToken("refresh-token")
                .authResponseDto(mock(AuthResponseDto.class))
                .build();
        when(authResponseFactory.generateAuthResponse(any(Account.class), any(UUID.class))).thenReturn(expectedResponse);
        when(loginAttemptFactory.successAttempt(any(Account.class), any(AuthSource.class))).thenReturn(mock(LoginAttempt.class));

        AuthResponseWithTokens result = authService.login(loginRequestDto, headers);

        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(expectedResponse);
        verify(loginAttemptRepository).save(any(LoginAttempt.class));
        verify(authResponseFactory).generateAuthResponse(any(Account.class), any(UUID.class));
    }

    @Test
    void login_shouldRecordFailedAttemptWhenPasswordIsInvalid() {

        when(accountRepository.findByLogin("testuser")).thenReturn(Optional.of(account));
        when(authProperties.getFailedAttemptsLifetime()).thenReturn(30);
        when(authProperties.getMaxFailedAttempts()).thenReturn(5);
        when(loginAttemptRepository.countFailedAttemptsSince(any(), any(), any())).thenReturn(0L);
        when(authSourceService.findOrCreateAuthSource(any(), any(), any(), any(), any())).thenReturn(authSource);
        when(hashPasswordGenerator.verifyPassword("password", "password")).thenReturn(false);
        when(loginAttemptFactory.failAttempt(any(Account.class), any(AuthSource.class))).thenReturn(mock(LoginAttempt.class));

        assertThatThrownBy(() -> authService.login(loginRequestDto, headers))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Неверный логин или пароль");

        verify(loginAttemptRepository).save(any(LoginAttempt.class));
        verify(authResponseFactory, never()).generateAuthResponse(any(), any());
    }

}