package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.controller.impl.PasswordRecoveryControllerImpl;
import aston.lab.authorizationserver.exception.handler.GlobalExceptionHandler;
import aston.lab.authorizationserver.service.PasswordRecoveryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@ExtendWith(MockitoExtension.class)
public class PasswordRecoveryControllerTest {

    private static final String URL_RESET_PASSWORD = "/v1.0/recovery/reset-password";
    private static final String URL_VALIDATE_CODE = "/v1.0/recovery/validate-code";
    private static final String URL_SET_NEW_PASSWORD = "/v1.0/recovery/set-new-password";

    private MockMvc mockMvc;

    @Mock
    private PasswordRecoveryService passwordRecoveryService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PasswordRecoveryControllerImpl(passwordRecoveryService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void resetPasswordReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String validBody = """
                {
                    "email": "test@test.com"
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
                .andExpect(status().isOk());

        verify(passwordRecoveryService, times(1)).resetPassword(any());
    }

    @Test
    void resetPasswordReturnBadRequestWhenInvalidEmail() throws Exception {
        // Arrange
        String invalidBody = """
                {
                    "email": "test"
                }
                """;

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_RESET_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: email: must be a well-formed email address"));

        verify(passwordRecoveryService, times(0)).resetPassword(any());
    }

    @Test
    void resetPasswordReturnBadRequestWhenInvalidBody() throws Exception {
        // Arrange
        String invalidBody = "INVALID BODY";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_RESET_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Предоставлен неверный тип данных"));

        verify(passwordRecoveryService, times(0)).resetPassword(any());
    }

    @Test
    void resetPasswordReturnBadRequestWhenBlankBody() throws Exception {
        // Arrange
        String invalidBody = "{ }";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_RESET_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: email: must not be null"));


        verify(passwordRecoveryService, times(0)).resetPassword(any());
    }

    @Test
    void validCode() throws Exception {

    }

    @Test
    void validCodeReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String validBody = """
                {
                    "email": "test@test.com"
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
                .andExpect(status().isOk());

        verify(passwordRecoveryService, times(1)).resetPassword(any());
    }

    @Test
    @Disabled
    void validateCodeReturnBadRequestWhenInvalidEmail() throws Exception {
        // Arrange
        String invalidBody = """
                {
                    "email": "test@test.com",
                    "resetCode": "123456"
                }
                """;

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_CODE)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: email: must be a well-formed email address"));


        verify(passwordRecoveryService, times(0)).validateCode(any());
    }

    @Test
    void validateCodeReturnBadRequestWhenInvalidBody() throws Exception {
        // Arrange
        String invalidBody = "INVALID BODY";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_CODE)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Предоставлен неверный тип данных"));


        verify(passwordRecoveryService, times(0)).validateCode(any());
    }

    @Test
    @Disabled
    void validateCodeReturnBadRequestWhenBlankBody() throws Exception {
        // Arrange
        String invalidBody = "{ }";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        post(URL_VALIDATE_CODE)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: email: must not be null, resetCode: Invalid" +
                        " Reset Code, resetCode: must not be null"));

        verify(passwordRecoveryService, times(0)).validateCode(any());
    }

    @Test
    @Disabled
    void setNewPasswordReturnOkWhenValidRequest() throws Exception {
        // Arrange
        String validBody = """
                {
                    "email": "test@test.com",
                    "newPassword": "12345678",
                    "confirmPassword": "12345678",
                    "resetCode": "123456"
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
        resultActions
                .andExpect(status().isOk());

        verify(passwordRecoveryService, times(1)).setNewPassword(any());
    }

}
