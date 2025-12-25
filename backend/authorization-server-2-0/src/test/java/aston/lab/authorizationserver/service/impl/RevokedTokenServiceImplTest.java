package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.config.JwtProperties;
import aston.lab.authorizationserver.data.repository.RevokedTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RevokedTokenServiceImplTest {

    @Mock
    private RevokedTokenRepository revokedTokenRepository;

    @Mock
    private JwtProperties jwtConfig;

    @InjectMocks
    private RevokedTokenServiceImpl revokedTokenService;

    private UUID jwtId;
    private long refreshTokenExpiration;

    @BeforeEach
    void setUp() {
        jwtId = UUID.randomUUID();
        refreshTokenExpiration = 86400L;
    }

    @Test
    @DisplayName("Успешный отзыв токена")
    void revokeToken_ShouldSaveRevokedTokenWithCorrectExpiration() {

        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(refreshTokenExpiration);

        LocalDateTime expectedExpiredAt = LocalDateTime.now().plusSeconds(refreshTokenExpiration);

        revokedTokenService.revokeToken(jwtId);

        verify(jwtConfig).getRefreshTokenExpiration();

        ArgumentCaptor<UUID> idCaptor = ArgumentCaptor.forClass(UUID.class);
        ArgumentCaptor<UUID> jtiCaptor = ArgumentCaptor.forClass(UUID.class);
        ArgumentCaptor<LocalDateTime> expiredAtCaptor = ArgumentCaptor.forClass(LocalDateTime.class);

        verify(revokedTokenRepository).saveRevokedTokenIfNotExists(
                idCaptor.capture(),
                jtiCaptor.capture(),
                expiredAtCaptor.capture()
        );

        UUID capturedId = idCaptor.getValue();
        assertNotNull(capturedId);
        assertNotEquals(jwtId, capturedId);

        UUID capturedJti = jtiCaptor.getValue();
        assertEquals(jwtId, capturedJti);

        LocalDateTime capturedExpiredAt = expiredAtCaptor.getValue();
        assertNotNull(capturedExpiredAt);
        assertTrue(capturedExpiredAt.isAfter(LocalDateTime.now().plusSeconds(refreshTokenExpiration - 1)));
        assertTrue(capturedExpiredAt.isBefore(LocalDateTime.now().plusSeconds(refreshTokenExpiration + 1)));
    }

    @Test
    @DisplayName("Проверка отозванного токена - токен отозван")
    void isRevoked_WhenTokenIsRevoked_ShouldReturnTrue() {

        when(revokedTokenRepository.existsByJti(jwtId)).thenReturn(true);

        boolean result = revokedTokenService.isRevoked(jwtId);

        assertTrue(result);
        verify(revokedTokenRepository).existsByJti(jwtId);
    }

    @Test
    @DisplayName("Проверка отозванного токена - токен не отозван")
    void isRevoked_WhenTokenIsNotRevoked_ShouldReturnFalse() {

        when(revokedTokenRepository.existsByJti(jwtId)).thenReturn(false);

        boolean result = revokedTokenService.isRevoked(jwtId);

        assertFalse(result);
        verify(revokedTokenRepository).existsByJti(jwtId);
    }

    @Test
    @DisplayName("Отзыв токена - использование времени истечения из конфигурации")
    void revokeToken_ShouldUseExpirationFromConfig() {

        long customExpiration = 7200L;
        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(customExpiration);

        LocalDateTime expectedExpiredAt = LocalDateTime.now().plusSeconds(customExpiration);

        revokedTokenService.revokeToken(jwtId);

        verify(jwtConfig).getRefreshTokenExpiration();

        ArgumentCaptor<LocalDateTime> expiredAtCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(revokedTokenRepository).saveRevokedTokenIfNotExists(any(), any(), expiredAtCaptor.capture());

        LocalDateTime capturedExpiredAt = expiredAtCaptor.getValue();
        assertTrue(capturedExpiredAt.isAfter(expectedExpiredAt.minusSeconds(1)));
        assertTrue(capturedExpiredAt.isBefore(expectedExpiredAt.plusSeconds(1)));
    }

    @Test
    @DisplayName("Отзыв токена - генерация нового UUID для записи")
    void revokeToken_ShouldGenerateNewUuidForRecord() {

        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(refreshTokenExpiration);

        revokedTokenService.revokeToken(jwtId);

        ArgumentCaptor<UUID> idCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(revokedTokenRepository).saveRevokedTokenIfNotExists(idCaptor.capture(), any(), any());

        UUID capturedId = idCaptor.getValue();
        assertNotNull(capturedId);
        assertNotEquals(jwtId, capturedId);
    }

    @Test
    @DisplayName("Множественный отзыв одного токена")
    void revokeToken_MultipleTimesForSameToken_ShouldCallRepositoryEachTime() {

        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(refreshTokenExpiration);

        revokedTokenService.revokeToken(jwtId);
        revokedTokenService.revokeToken(jwtId);
        revokedTokenService.revokeToken(jwtId);

        verify(revokedTokenRepository, times(3)).saveRevokedTokenIfNotExists(any(), eq(jwtId), any());

        ArgumentCaptor<UUID> idCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(revokedTokenRepository, times(3)).saveRevokedTokenIfNotExists(idCaptor.capture(), any(), any());

        var capturedIds = idCaptor.getAllValues();
        assertEquals(3, capturedIds.size());
        assertNotEquals(capturedIds.get(0), capturedIds.get(1));
        assertNotEquals(capturedIds.get(1), capturedIds.get(2));
        assertNotEquals(capturedIds.get(0), capturedIds.get(2));
    }

    @Test
    @DisplayName("Проверка отозванного токена - вызов с правильным JTI")
    void isRevoked_ShouldCallRepositoryWithCorrectJti() {
        UUID differentJwtId = UUID.randomUUID();
        when(revokedTokenRepository.existsByJti(differentJwtId)).thenReturn(true);

        boolean result = revokedTokenService.isRevoked(differentJwtId);

        assertTrue(result);
        verify(revokedTokenRepository).existsByJti(differentJwtId);
    }

    @Test
    @DisplayName("Отзыв токена с нулевым временем истечения")
    void revokeToken_WithZeroExpiration_ShouldSaveWithCurrentTime() {

        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(0L);

        LocalDateTime expectedExpiredAt = LocalDateTime.now();

        revokedTokenService.revokeToken(jwtId);

        ArgumentCaptor<LocalDateTime> expiredAtCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(revokedTokenRepository).saveRevokedTokenIfNotExists(any(), any(), expiredAtCaptor.capture());

        LocalDateTime capturedExpiredAt = expiredAtCaptor.getValue();
        assertNotNull(capturedExpiredAt);
        assertTrue(capturedExpiredAt.isAfter(expectedExpiredAt.minusSeconds(1)));
        assertTrue(capturedExpiredAt.isBefore(expectedExpiredAt.plusSeconds(1)));
    }

    @Test
    @DisplayName("Отзыв токена с отрицательным временем истечения")
    void revokeToken_WithNegativeExpiration_ShouldSaveWithPastTime() {
        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(-3600L);

        LocalDateTime expectedExpiredAt = LocalDateTime.now().minusHours(1);

        revokedTokenService.revokeToken(jwtId);
        
        ArgumentCaptor<LocalDateTime> expiredAtCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(revokedTokenRepository).saveRevokedTokenIfNotExists(any(), any(), expiredAtCaptor.capture());

        LocalDateTime capturedExpiredAt = expiredAtCaptor.getValue();
        assertNotNull(capturedExpiredAt);
        assertTrue(capturedExpiredAt.isBefore(LocalDateTime.now()));
    }

}