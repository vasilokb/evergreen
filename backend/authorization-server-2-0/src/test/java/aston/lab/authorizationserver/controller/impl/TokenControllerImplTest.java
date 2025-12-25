package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.dto.request.RefreshTokenRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateTokenRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.TokenValidationResponse;
import aston.lab.authorizationserver.service.TokenService;
import aston.lab.authorizationserver.util.CookieUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenControllerImplTest {

    @Mock
    private TokenService tokenService;

    @Mock
    private CookieUtil cookieUtil;

    @Mock
    private ServletRequestAttributes servletRequestAttributes;

    @Mock
    private HttpServletResponse httpServletResponse;

    @InjectMocks
    private TokenControllerImpl tokenController;

    @BeforeEach
    void setUp() {

        RequestContextHolder.setRequestAttributes(servletRequestAttributes);
    }

    @Test
    @DisplayName("Успешная валидация токена")
    void validateToken_ShouldReturnTokenValidationResponse() {

        ValidateTokenRequestDto requestDto = new ValidateTokenRequestDto();
        requestDto.setAccessToken("test.access.token");

        TokenValidationResponse expectedResponse = new TokenValidationResponse(
                UUID.randomUUID().toString(),
                List.of("ROLE_USER")
        );

        when(tokenService.validateToken(requestDto)).thenReturn(expectedResponse);

        ResponseEntity<TokenValidationResponse> response = tokenController.validateToken(requestDto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(expectedResponse, response.getBody());
        verify(tokenService).validateToken(requestDto);
    }

    @Test
    @DisplayName("Успешное обновление токена с добавлением кук")
    void refreshToken_ShouldReturnAuthResponseAndAddCookies() {

        RefreshTokenRequestDto requestDto = RefreshTokenRequestDto.builder()
                .refreshToken("test.refresh.token")
                .build();

        AuthResponseDto authResponseDto = AuthResponseDto.builder()
                .accessToken("new.access.token")
                .refreshToken("new.refresh.token")
                .employeeId(UUID.randomUUID())
                .role("ROLE_USER")
                .expires("01 Jan 2024 00:00:00 UTC")
                .build();

        AuthResponseWithTokens responseWithTokens = AuthResponseWithTokens.builder()
                .authResponseDto(authResponseDto)
                .accessToken("new.access.token")
                .refreshToken("new.refresh.token")
                .build();

        when(tokenService.refreshToken(requestDto)).thenReturn(responseWithTokens);
        when(servletRequestAttributes.getResponse()).thenReturn(httpServletResponse);

        ResponseEntity<AuthResponseDto> response = tokenController.refreshToken(requestDto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(authResponseDto, response.getBody());

        verify(tokenService).refreshToken(requestDto);
        verify(cookieUtil).addAuthCookies(httpServletResponse, "new.access.token", "new.refresh.token");
    }

    @Test
    @DisplayName("Обновление токена - HttpServletResponse равен null")
    void refreshToken_WhenHttpServletResponseIsNull_ShouldLogWarning() {

        RefreshTokenRequestDto requestDto = RefreshTokenRequestDto.builder()
                .refreshToken("test.refresh.token")
                .build();

        AuthResponseDto authResponseDto = AuthResponseDto.builder()
                .accessToken("new.access.token")
                .refreshToken("new.refresh.token")
                .employeeId(UUID.randomUUID())
                .role("ROLE_USER")
                .expires("01 Jan 2024 00:00:00 UTC")
                .build();

        AuthResponseWithTokens responseWithTokens = AuthResponseWithTokens.builder()
                .authResponseDto(authResponseDto)
                .accessToken("new.access.token")
                .refreshToken("new.refresh.token")
                .build();

        when(tokenService.refreshToken(requestDto)).thenReturn(responseWithTokens);
        when(servletRequestAttributes.getResponse()).thenReturn(null);

        ResponseEntity<AuthResponseDto> response = tokenController.refreshToken(requestDto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(authResponseDto, response.getBody());

        verify(tokenService).refreshToken(requestDto);
        verify(cookieUtil, never()).addAuthCookies(any(), any(), any());
    }

    @Test
    @DisplayName("Обновление токена - ServletRequestAttributes равен null")
    void refreshToken_WhenServletRequestAttributesIsNull_ShouldLogWarning() {

        RefreshTokenRequestDto requestDto = RefreshTokenRequestDto.builder()
                .refreshToken("test.refresh.token")
                .build();

        AuthResponseDto authResponseDto = AuthResponseDto.builder()
                .accessToken("new.access.token")
                .refreshToken("new.refresh.token")
                .employeeId(UUID.randomUUID())
                .role("ROLE_USER")
                .expires("01 Jan 2024 00:00:00 UTC")
                .build();

        AuthResponseWithTokens responseWithTokens = AuthResponseWithTokens.builder()
                .authResponseDto(authResponseDto)
                .accessToken("new.access.token")
                .refreshToken("new.refresh.token")
                .build();

        RequestContextHolder.setRequestAttributes(null);

        when(tokenService.refreshToken(requestDto)).thenReturn(responseWithTokens);

        ResponseEntity<AuthResponseDto> response = tokenController.refreshToken(requestDto);

        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        assertEquals(authResponseDto, response.getBody());

        verify(tokenService).refreshToken(requestDto);
        verify(cookieUtil, never()).addAuthCookies(any(), any(), any());
    }

}
