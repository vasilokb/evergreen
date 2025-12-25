package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.dto.request.RefreshTokenRequestDto;
import aston.lab.authorizationserver.exception.TokenRevokedException;
import aston.lab.authorizationserver.factory.AuthResponseFactory;
import aston.lab.authorizationserver.provider.JwtTokenProvider;
import aston.lab.authorizationserver.service.RevokedTokenService;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenServiceImplTest {

    @Mock
    private AuthResponseFactory authResponseFactory;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private RevokedTokenService revokedTokenService;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private DecodedJWT decodedJWT;

    @InjectMocks
    private TokenServiceImpl tokenService;

    private UUID jwtId;
    private UUID employeeId;
    private UUID accountId;
    private String refreshToken;


    @BeforeEach
    void setUp() {
        jwtId = UUID.randomUUID();
        employeeId = UUID.randomUUID();
        accountId = UUID.randomUUID();
        refreshToken = "test.refresh.token";
    }

    @Test
    @DisplayName("Обновление токена - отозванный refresh token")
    void refreshToken_WhenRefreshTokenRevoked_ShouldThrowException() {

        RefreshTokenRequestDto requestDto = RefreshTokenRequestDto.builder()
                .refreshToken(refreshToken)
                .build();

        when(jwtTokenProvider.validateRefreshToken(refreshToken)).thenReturn(decodedJWT);
        when(decodedJWT.getId()).thenReturn(jwtId.toString());
        when(revokedTokenService.isRevoked(jwtId)).thenReturn(true);


        assertThrows(TokenRevokedException.class,
                () -> tokenService.refreshToken(requestDto));

        verify(jwtTokenProvider).validateRefreshToken(refreshToken);
        verify(revokedTokenService).isRevoked(jwtId);
        verify(revokedTokenService, never()).revokeToken(any());
        verify(accountRepository, never()).findByEmployeeId(any());
        verify(authResponseFactory, never()).generateAuthResponse(any(), any());
    }

    @Test
    @DisplayName("Обновление токена - аккаунт не найден")
    void refreshToken_WhenAccountNotFound_ShouldThrowException() {

        RefreshTokenRequestDto requestDto = RefreshTokenRequestDto.builder()
                .refreshToken(refreshToken)
                .build();

        when(jwtTokenProvider.validateRefreshToken(refreshToken)).thenReturn(decodedJWT);
        when(decodedJWT.getId()).thenReturn(jwtId.toString());
        when(revokedTokenService.isRevoked(jwtId)).thenReturn(false);
        when(decodedJWT.getSubject()).thenReturn(employeeId.toString());
        when(accountRepository.findByEmployeeId(employeeId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> tokenService.refreshToken(requestDto));

        assertEquals("Аккаунт для данного сотрудника не найден", exception.getMessage());

        verify(jwtTokenProvider).validateRefreshToken(refreshToken);
        verify(revokedTokenService).isRevoked(jwtId);
        verify(revokedTokenService).revokeToken(jwtId);
        verify(accountRepository).findByEmployeeId(employeeId);
        verify(authResponseFactory, never()).generateAuthResponse(any(), any());
    }

    @Test
    @DisplayName("Валидация токена с null параметрами - должно бросить исключение")
    void validateToken_WithNullParameters_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> tokenService.validateToken(null));
    }

    @Test
    @DisplayName("Обновление токена с null параметрами - должно бросить исключение")
    void refreshToken_WithNullParameters_ShouldThrowException() {

        assertThrows(NullPointerException.class,
                () -> tokenService.refreshToken(null));
    }

    @Test
    @DisplayName("Обновление токена - неверный формат employee ID")
    void refreshToken_WithInvalidEmployeeIdFormat_ShouldThrowException() {

        RefreshTokenRequestDto requestDto = RefreshTokenRequestDto.builder()
                .refreshToken(refreshToken)
                .build();

        when(jwtTokenProvider.validateRefreshToken(refreshToken)).thenReturn(decodedJWT);
        when(decodedJWT.getId()).thenReturn(jwtId.toString());
        when(revokedTokenService.isRevoked(jwtId)).thenReturn(false);
        when(decodedJWT.getSubject()).thenReturn("invalid-uuid-format");

        assertThrows(IllegalArgumentException.class,
                () -> tokenService.refreshToken(requestDto));

        verify(accountRepository, never()).findByEmployeeId(any());
    }

}
