package aston.lab.authorizationserver.controller.integration;

import aston.lab.authorizationserver.provider.JwtTokenProvider;
import aston.lab.authorizationserver.service.RevokedTokenService;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class TokenControllerTest {

    private final static String URL_VALIDATE_TOKEN = "/api/auth/v1.0/token/validate";
    private final static String URL_REFRESH_TOKEN = "/api/auth/v1.0/token/refresh";

    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class MockConfig {

        @Bean
        public RevokedTokenService revokedTokenService() {
            return Mockito.mock(RevokedTokenService.class);
        }

    }

    @Autowired
    private RevokedTokenService revokedTokenService;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Test
    void validateTokenReturnOkWhenValidAccessToken() throws Exception {
        // Arrange
        String accessToken = tokenProvider.generateAccessToken(UUID.randomUUID().toString(),
                UUID.randomUUID().toString(), "ROLE_ADMIN");
        String validBody = String.format("""
                {
                    "accessToken": "%s"
                }
                """, accessToken);

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions.andExpect(status().isOk());
    }

    @Test
    void validateTokenReturnForbiddenWhenRevokedAccessToken() throws Exception {
        // Arrange
        UUID JWTId = UUID.randomUUID();
        String accessToken = tokenProvider.generateAccessToken(JWTId.toString(),
                UUID.randomUUID().toString(), "ROLE_ADMIN");
        String validBody = String.format("""
                {
                    "accessToken": "%s"
                }
                """, accessToken);
        Mockito.when(revokedTokenService.isRevoked(JWTId)).thenReturn(true);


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
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Доступ запрещён"));
    }

    @Test
    void validateTokenReturnUnauthorizedWhenInvalidAccessToken() throws Exception {
        // Arrange
        String validBody = """
                {
                    "accessToken": "bad.jwt.token"
                }
                """;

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
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Некорректный токен"));
    }

    @Test
    @Disabled
    void refreshTokenReturnOkWhenValidRefreshToken() throws Exception {
        // Arrange
        String refreshToken = tokenProvider.generateRefreshToken(UUID.randomUUID().toString(),
                UUID.randomUUID().toString());
        String validBody = String.format("""
                {
                    "refreshToken": "%s"
                }
                """, refreshToken);

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_REFRESH_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions.andExpect(status().isOk());
    }

    @Test
    void refreshTokenReturnForbiddenWhenRevokedRefreshToken() throws Exception {
        // Arrange
        UUID JWTId = UUID.randomUUID();
        String refreshToken = tokenProvider.generateRefreshToken(JWTId.toString(),
                UUID.randomUUID().toString());
        String validBody = String.format("""
                {
                    "refreshToken": "%s"
                }
                """, refreshToken);
        Mockito.when(revokedTokenService.isRevoked(JWTId)).thenReturn(true);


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
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Доступ запрещён"));
    }

    @Test
    void refreshTokenReturnBadRequestWhenValidRefreshTokenAndEmployeeNotFound() throws Exception {
        // Arrange
        String employeeId = UUID.randomUUID().toString();
        String refreshToken = tokenProvider.generateRefreshToken(UUID.randomUUID().toString(), employeeId);
        String validBody = String.format("""
                {
                    "refreshToken": "%s"
                }
                """, refreshToken);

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
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Сотрудник с id = " + employeeId + " не найден"));
    }

    @Test
    void refreshTokenReturnUnauthorizedWhenInvalidRefreshToken() throws Exception {
        // Arrange
        String validBody = """
                {
                    "refreshToken": "bad.jwt.token"
                }
                """;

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
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Некорректный токен"));
    }

}
