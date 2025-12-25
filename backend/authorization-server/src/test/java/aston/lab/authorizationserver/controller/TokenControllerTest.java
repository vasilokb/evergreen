package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.controller.impl.TokenControllerImpl;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.TokenValidationResponse;
import aston.lab.authorizationserver.exception.handler.GlobalExceptionHandler;
import aston.lab.authorizationserver.service.TokenService;
import aston.lab.authorizationserver.util.CookieUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class TokenControllerTest {

    private final static String URL_VALIDATE_TOKEN = "/v1.0/token/validate";
    private final static String URL_REFRESH_TOKEN = "/v1.0/token/refresh";

    private MockMvc mockMvc;

    @Mock
    private TokenService tokenService;

    @Mock
    private CookieUtil cookieUtil;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TokenControllerImpl(tokenService, cookieUtil))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void validateTokenReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String validBody = """
                {
                    "accessToken": "token"
                }
                """;

        TokenValidationResponse mockResponse = TokenValidationResponse.builder()
                .accountId("5424b19b-c457-4cd0-afeb-9489c6e93184")
                .roles(List.of("ADMIN"))
                .build();
        when(tokenService.validateToken(any())).thenReturn(mockResponse);

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountId").value("5424b19b-c457-4cd0-afeb-9489c6e93184"))
                .andExpect(jsonPath("$.roles[0]").value("ADMIN"));

        verify(tokenService, times(1)).validateToken(any());
    }

    @Test
    void validateTokenReturnBadRequestWhenInvalidBody() throws Exception {
        // Arrange
        String invalidBody = "INVALID BODY";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Предоставлен неверный тип данных"));

        verify(tokenService, times(0)).validateToken(any());
    }

    @Test
    void validateTokenReturnBadRequestWhenBlankBody() throws Exception {
        // Arrange
        String invalidBody = "{ }";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: accessToken: must not be null"));

        verify(tokenService, times(0)).validateToken(any());
    }

    @Test
    void refreshTokenReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String validBody = """
                {
                    "refreshToken": "token"
                }
                """;

        AuthResponseDto authResponseDto = AuthResponseDto.builder()
                .expires("04 Jun 2025 10:00:00 UTC")
                .employeeId(UUID.randomUUID())
                .role("USER")
                .build();
        AuthResponseWithTokens responseWithTokens = AuthResponseWithTokens.builder()
                .authResponseDto(authResponseDto)
                .accessToken("mockAccessToken")
                .refreshToken("mockRefreshToken")
                .build();
        when(tokenService.refreshToken(any())).thenReturn(responseWithTokens);

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_REFRESH_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expires").value("04 Jun 2025 10:00:00 UTC"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(tokenService, times(1)).refreshToken(any());
        verify(cookieUtil, times(1)).addAuthCookies(any(HttpServletResponse.class)
                , eq("mockAccessToken"), eq("mockRefreshToken"));
    }

    @Test
    void refreshTokenReturnBadRequestWhenInvalidBody() throws Exception {
        // Arrange
        String invalidBody = "INVALID BODY";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_REFRESH_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Предоставлен неверный тип данных"));

        verify(tokenService, times(0)).refreshToken(any());
    }

    @Test
    void refreshTokenReturnBadRequestWhenBlankBody() throws Exception {
        // Arrange
        String invalidBody = "{ }";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_REFRESH_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: refreshToken: must not be null"));

        verify(tokenService, times(0)).refreshToken(any());
    }

}
