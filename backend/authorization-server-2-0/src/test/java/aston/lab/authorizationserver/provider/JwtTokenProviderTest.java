package aston.lab.authorizationserver.provider;

import aston.lab.authorizationserver.config.JwtProperties;
import aston.lab.authorizationserver.exception.TokenInvalidException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    @Mock
    private JwtProperties jwtConfig;

    @InjectMocks
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        when(jwtConfig.getSecret()).thenReturn("test-secret-key-for-unit-tests-2024");
    }

    @Test
    void generateAccessToken_WithValidParameters_ShouldReturnToken() {
    
        when(jwtConfig.getAccessTokenExpiration()).thenReturn(3600L);

        String jwtId = "12345";
        String subject = "user123";
        String scope = "ROLE_USER";

        String token = jwtTokenProvider.generateAccessToken(jwtId, subject, scope);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        verify(jwtConfig).getAccessTokenExpiration();
    }

    @Test
    void generateRefreshToken_WithValidParameters_ShouldReturnToken() {

        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(86400L);

        String jwtId = "12345";
        String subject = "user123";

        String token = jwtTokenProvider.generateRefreshToken(jwtId, subject);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        verify(jwtConfig).getRefreshTokenExpiration();
    }

    @Test
    void validateAccessToken_WithValidToken_ShouldReturnDecodedJWT() {

        when(jwtConfig.getAccessTokenExpiration()).thenReturn(3600L);

        String validToken = jwtTokenProvider.generateAccessToken("123", "user123", "ROLE_USER");

        DecodedJWT result = jwtTokenProvider.validateAccessToken(validToken);

        assertNotNull(result);
        assertEquals("user123", result.getSubject());
        assertEquals("123", result.getId());
    }

    @Test
    void validateRefreshToken_WithValidToken_ShouldReturnDecodedJWT() {

        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(86400L);

        String validToken = jwtTokenProvider.generateRefreshToken("123", "user123");

        DecodedJWT result = jwtTokenProvider.validateRefreshToken(validToken);

        assertNotNull(result);
        assertEquals("user123", result.getSubject());
        assertEquals("123", result.getId());
    }

    @Test
    void validateAccessToken_WithInvalidToken_ShouldThrowException() {

        String invalidToken = "invalid.token.here";

        assertThrows(TokenInvalidException.class, () ->
                jwtTokenProvider.validateAccessToken(invalidToken));
    }

    @Test
    void validateRefreshToken_WithInvalidToken_ShouldThrowException() {
        String invalidToken = "invalid.token.here";

        assertThrows(TokenInvalidException.class, () ->
                jwtTokenProvider.validateRefreshToken(invalidToken));
    }

    @Test
    void getAccessTokenExpiration_WithValidToken_ShouldReturnExpiration() {

        when(jwtConfig.getAccessTokenExpiration()).thenReturn(3600L);

        String validToken = jwtTokenProvider.generateAccessToken("123", "user123", "ROLE_USER");

        long expiration = jwtTokenProvider.getAccessTokenExpiration(validToken);

        assertTrue(expiration > System.currentTimeMillis());
    }

    @Test
    void getRefreshTokenExpiration_WithValidToken_ShouldReturnExpiration() {

        when(jwtConfig.getRefreshTokenExpiration()).thenReturn(86400L);

        String validToken = jwtTokenProvider.generateRefreshToken("123", "user123");


        long expiration = jwtTokenProvider.getRefreshTokenExpiration(validToken);


        assertTrue(expiration > System.currentTimeMillis());
    }

    @Test
    void validateAccessToken_WithExpiredToken_ShouldThrowTokenExpiredException() {

        when(jwtConfig.getAccessTokenExpiration()).thenReturn(-3600L);

        String expiredToken = jwtTokenProvider.generateAccessToken("123", "user123", "ROLE_USER");

        assertThrows(TokenExpiredException.class, () ->
                jwtTokenProvider.validateAccessToken(expiredToken));
    }

}