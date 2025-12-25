package aston.lab.authorizationserver.controller.integration;

import aston.lab.authorizationserver.service.ResetCodeService;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PasswordRecoveryControllerTest {

    private final static String URL_RESET_PASSWORD = "/api/auth/v1.0/recovery/reset-password";
    private final static String URL_VALIDATE_CODE = "/api/auth/v1.0/recovery/validate-code";
    private final static String URL_SET_NEW_PASSWORD = "/api/auth/v1.0/recovery/set-new-password";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResetCodeService resetCodeService;

    @TestConfiguration
    static class MockConfig {

        @Bean
        public ResetCodeService resetCodeService() {
            return Mockito.mock(ResetCodeService.class);
        }

    }

    @Test
    @Disabled
    void resetPasswordReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String validBody = """
                {
                    "email": "admin@test.com"
                }
                """;

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_RESET_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions.andExpect(status().isOk());
    }


    @Test
    void resetPasswordReturnBadRequestWhenEmployeeNotFoundByEmail() throws Exception {
        // Arrange
        String validBody = """
                {
                    "email": "admin@test.com"
                }
                """;

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_RESET_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Аккаунт с таким email не найден"));
    }

    @Test
    void validateCodeReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String email = "admin@test.com";
        String resetCode = "123456";
        String validBody = String.format("""
                {
                    "email": "%s",
                    "resetCode": "%s"
                }
                """, email, resetCode);
        Mockito.when(resetCodeService.existResetCode(email, resetCode)).thenReturn(true);

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_CODE)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions.andExpect(status().isOk());
    }

    @Test
    void validateCodeReturnBadRequestWhenIncorrectResetCode() throws Exception {
        // Arrange
        String email = "admin@test.com";
        String resetCode = "123456";
        String validBody = String.format("""
                {
                    "email": "%s",
                    "resetCode": "%s"
                }
                """, email, resetCode);
        Mockito.when(resetCodeService.existResetCode(email, resetCode)).thenReturn(false);

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_CODE)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректный код"));
    }

    @Test
    @Disabled
    void setNewPasswordReturnOkWhenValidRefreshToken() throws Exception {
        // Arrange
        String validBody = """
                {
                    "email": "admin@test.com",
                    "resetCode": "123456",
                    "newPassword": "pwd",
                    "confirmPassword": "pwd"
                }
                """;

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_SET_NEW_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions.andExpect(status().isOk());
    }

    @Test
    void setNewPasswordReturnBadRequestWhenIncorrectResetCode() throws Exception {
        // Arrange
        String email = "admin@test.com";
        String resetCode = "123456";
        String validBody = String.format("""
                {
                    "email": "%s",
                    "resetCode": "%s",
                    "newPassword": "12aZ!!78",
                    "confirmPassword": "12aZ!!78"
                }
                """, email, resetCode);
        Mockito.when(resetCodeService.existResetCode(email, resetCode)).thenReturn(false);

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_SET_NEW_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректный код"));
    }

}
