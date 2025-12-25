package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.controller.impl.ProfileControllerImpl;
import aston.lab.authorizationserver.dto.request.EmployeePhotoRequestDto;
import aston.lab.authorizationserver.dto.request.UpdateEmployeeDataDto;
import aston.lab.authorizationserver.exception.handler.GlobalExceptionHandler;
import aston.lab.authorizationserver.filter.JwtAuthentication;
import aston.lab.authorizationserver.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.CoreMatchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    private static final String URL_GET_EMPLOYEE_PROFILE = "/v1.0/profile/%s";
    private static final String URL_CHANGE_PASSWORD = "/v1.0/profile/password";
    private static final String URL_REQUEST_FOR_UPDATE = "/v1.0/profile/%s/update";

    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;

    @Mock
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProfileControllerImpl(employeeService))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private MockMultipartFile buildUserFile(String json) {
        return new MockMultipartFile(
                "user",
                "user.json",
                MediaType.APPLICATION_JSON_VALUE,
                json.getBytes(StandardCharsets.UTF_8)
        );
    }

    @Test
    void getEmployeeProfileReturnOkWhenValidEmployeeId() throws Exception {
        // Arrange
        UUID validEmployeeId = UUID.randomUUID();

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        get(String.format(URL_GET_EMPLOYEE_PROFILE, validEmployeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk());

        verify(employeeService, times(1)).getEmployeeProfile(any());
    }

    @Test
    void getEmployeeProfileReturnBadRequestWhenInvalidEmployeeId() throws Exception {
        // Arrange
        String invalidEmployeeId = "invalid-uuid";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        get(String.format(URL_GET_EMPLOYEE_PROFILE, invalidEmployeeId))
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Неверный формат параметра 'id': invalid-uuid"));

        verify(employeeService, times(0)).getEmployeeProfile(any());
    }

    @Test
    void changePasswordReturnOkWhenValidRequest() throws Exception {
        // Arrange
        SecurityContext securityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(getJwtAuthenticationAsAdmin());

        String validBody = """
                {
                    "currentPassword": "oldPassword1!",
                    "newPassword": "newPassword1!",
                    "confirmPassword": "newPassword1!"
                }
                """;

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        patch(URL_CHANGE_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk());

        verify(employeeService, times(1)).changeEmployeePassword(any(), any());
    }

    @Test
    void changePasswordReturnOkWhenInvalidConfirmPassword() throws Exception {
        // Arrange
        String invalidBody = """
                {
                    "currentPassword": "oldPassword1!",
                    "newPassword": "newPassword1!",
                    "confirmPassword": "invalidConfirmPassword1!"
                }
                """;

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        patch(URL_CHANGE_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Ошибка валидации: confirmPassword: Пароли должны совпадать"));

        verify(employeeService, times(0)).changeEmployeePassword(any(), any());
    }

    @Test
    void changePasswordReturnBadRequestWhenBlankBody() throws Exception {
        // Arrange
        String invalidBody = "{ }";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        patch(URL_CHANGE_PASSWORD)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidBody)
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", allOf(
                        containsString("confirmPassword: Пароли должны совпадать"),
                        containsString("confirmPassword: must not be null"),
                        containsString("newPassword: must not be null"),
                        containsString("newPassword: Пароль должен содержать от 8 символов, " +
                                "минимум одна строчная, заглавная, цифра и спецсимвол, без пробелов")
                )));

        verify(employeeService, times(0)).changeEmployeePassword(any(), any());
    }

    @Test
    void sendRequestForUpdateReturnOkWhenValidRequest() throws Exception {
        // Arrange
        UUID validEmployeeId = UUID.randomUUID();
        String validBody = """
                {
                    "firstName": "Иван",
                    "middleName": "Петрович",
                    "lastName": "Сидоров",
                    "birthday": "1990-05-20T00:00:00",
                    "startDate": "2022-01-10T09:00:00",
                    "endDate": "2025-12-31T18:00:00",
                    "accountId": "123e4567-e89b-12d3-a456-426614174000",
                    "positionId": "987e6543-e21b-45c9-b678-123456789abc",
                    "email": "ivan@mail.com"
                }
                """;

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        multipart(String.format(URL_REQUEST_FOR_UPDATE, validEmployeeId))
                                .file(buildUserFile(validBody))
                                .with(request -> {
                                    request.setMethod(HttpMethod.PATCH.name());
                                    return request;
                                })
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isOk());

        verify(employeeService, times(1)).sendRequestForEmployeeUpdate(any(), any(), any());
    }

    @Test
    void sendRequestForUpdateReturnBadRequestWhenInvalidBody() throws Exception {
        // Arrange
        UUID employeeId = UUID.randomUUID();
        String invalidBody = "INVALID BODY";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        multipart(String.format(URL_REQUEST_FOR_UPDATE, employeeId))
                                .file(buildUserFile(objectMapper.writeValueAsString(invalidBody)))
                                .with(request -> {
                                    request.setMethod(HttpMethod.PATCH.name());
                                    return request;
                                })
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Предоставлен неверный тип данных"));

        verify(employeeService, times(0)).sendRequestForEmployeeUpdate(any(), any(), any());
    }

    @Test
    void sendRequestForUpdateReturnBadRequestWhenNoChanges() throws Exception {
        UUID employeeId = UUID.randomUUID();
        UpdateEmployeeDataDto requestDto = UpdateEmployeeDataDto.builder().build();
        String emptyBody = """
                {}""";


        doThrow(new IllegalArgumentException("Нет изменений для обновления"))
                .when(employeeService).sendRequestForEmployeeUpdate(employeeId, requestDto,
                        null);

        mockMvc.perform(multipart(String.format(URL_REQUEST_FOR_UPDATE, employeeId))
                        .file(buildUserFile(emptyBody))
                        .with(request -> {
                            request.setMethod(HttpMethod.PATCH.name());
                            return request;
                        }))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Нет изменений для обновления"));

        verify(employeeService, times(1)).sendRequestForEmployeeUpdate(employeeId,
                requestDto, null);
    }


    @Test
    void sendRequestForUpdateReturnBadRequestWhenBodyWithoutEmployeeData() throws Exception {
        UUID employeeId = UUID.randomUUID();

        String url = String.format(URL_REQUEST_FOR_UPDATE, employeeId);
        UpdateEmployeeDataDto requestDto = UpdateEmployeeDataDto.builder().email("example@example.com").build();

        doThrow(new IllegalArgumentException("Нет изменений для обновления"))
                .when(employeeService).sendRequestForEmployeeUpdate(employeeId, requestDto,
                        null);

        mockMvc.perform(
                        multipart(url)
                                .file(buildUserFile(objectMapper.writeValueAsString(requestDto)))
                                .with(request -> {
                                    request.setMethod(HttpMethod.PATCH.name());
                                    return request;
                                })
                )
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Нет изменений для обновления"));

        verify(employeeService, times(1)).sendRequestForEmployeeUpdate(employeeId,
                requestDto, null);
    }

    @Test
    void sendRequestForUpdateReturnBadRequestWhenInvalidEmployeeId() throws Exception {
        // Arrange
        String invalidEmployeeId = "invalid-uuid";

        // Act
        ResultActions resultActions = mockMvc
                .perform(
                        multipart(String.format(URL_REQUEST_FOR_UPDATE, invalidEmployeeId))
                                .file(buildUserFile("{}"))
                                .with(request -> {
                                    request.setMethod(HttpMethod.PATCH.name());
                                    return request;
                                })
                )
                .andDo(print());

        // Assert
        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Неверный формат параметра 'id': invalid-uuid"));

        verify(employeeService, times(0)).sendRequestForEmployeeUpdate(any(), any(), any());
    }

    private static Authentication getJwtAuthenticationAsAdmin() {
        String employeeId = "11111111-1111-1111-1111-111111111111";
        String jwtId = "22222222-2222-2222-2222-222222222222";
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));

        return new JwtAuthentication(jwtId, employeeId, authorities);
    }

}
