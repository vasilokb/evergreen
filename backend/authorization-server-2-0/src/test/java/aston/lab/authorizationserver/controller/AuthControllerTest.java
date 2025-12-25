package aston.lab.authorizationserver.controller;

import aston.lab.authorizationserver.constant.CustomHttpHeaders;
import aston.lab.authorizationserver.controller.impl.AuthControllerImpl;
import aston.lab.authorizationserver.dto.request.LoginRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.exception.handler.GlobalExceptionHandler;
import aston.lab.authorizationserver.filter.JwtAuthentication;
import aston.lab.authorizationserver.service.AccountService;
import aston.lab.authorizationserver.service.AuthService;
import aston.lab.authorizationserver.util.CookieUtil;
import aston.lab.authorizationserver.validator.RequestHeadersArgumentResolver;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private static final String URL_LOGIN = "/v1.0/login";
    private static final String URL_LOGOUT = "/v1.0/logout";
    private static final String URL_ROLE_CHANGE = "/v1.0/auth/role";

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @Mock
    private AccountService accountService;

    @Mock
    private CookieUtil cookieUtil;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new AuthControllerImpl(authService, cookieUtil, accountService))
                .setCustomArgumentResolvers(new RequestHeadersArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void loginReturnOkWhenValidRequest() throws Exception {

        Map<String, String> validHeaders = Map.of(
                HttpHeaders.USER_AGENT, "Mozilla/5.0",
                CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                CustomHttpHeaders.X_DEVICE_ID, UUID.randomUUID().toString()
        );
        String validBody = "{ \"login\": \"user\", \"password\": \"password\" }";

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
        when(authService.login(any(LoginRequestDto.class), any(Map.class))).thenReturn(responseWithTokens);


        ResultActions resultActions = mockMvc
                .perform(createPostRequest(URL_LOGIN, validHeaders, validBody))
                .andDo(print());


        resultActions.andExpect(status().isOk())
                .andExpect(jsonPath("$.expires").value("04 Jun 2025 10:00:00 UTC"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(authService, times(1)).login(any(), any());
        verify(cookieUtil, times(1)).addAuthCookies(any(HttpServletResponse.class)
                , eq("mockAccessToken"), eq("mockRefreshToken"));
    }

    @Test
    void loginReturnBadRequestWhenInvalidBody() throws Exception {

        Map<String, String> validHeaders = Map.of(
                HttpHeaders.USER_AGENT, "Mozilla/5.0",
                CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                CustomHttpHeaders.X_DEVICE_ID, UUID.randomUUID().toString()
        );
        String invalidBody = "INVALID BODY";

        ResultActions resultActions = mockMvc
                .perform(createPostRequest(URL_LOGIN, validHeaders, invalidBody))
                .andDo(print());

        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Некорректный формат запроса. Проверьте отправленные данные"));

        verify(authService, never()).login(any(), any());
    }

    @Test
    void loginReturnBadRequestWhenBlankBody() throws Exception {

        Map<String, String> validHeaders = Map.of(
                HttpHeaders.USER_AGENT, "Mozilla/5.0",
                CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                CustomHttpHeaders.X_DEVICE_ID, UUID.randomUUID().toString()
        );
        String invalidBody = "{ }";


        ResultActions resultActions = mockMvc
                .perform(createPostRequest(URL_LOGIN, validHeaders, invalidBody))
                .andDo(print());


        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: login: Логин не может быть пустым, " +
                        "password: Пароль не может быть пустым"));

        verify(authService, never()).login(any(), any());
    }

    @Test
    void loginReturnBadRequestWhenBodyWithoutLogin() throws Exception {

        Map<String, String> validHeaders = Map.of(
                HttpHeaders.USER_AGENT, "Mozilla/5.0",
                CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                CustomHttpHeaders.X_DEVICE_ID, UUID.randomUUID().toString()
        );
        String bodyWithoutLogin = """
                {
                    "password": "password"
                }
                """;


        ResultActions resultActions = mockMvc
                .perform(createPostRequest(URL_LOGIN, validHeaders, bodyWithoutLogin))
                .andDo(print());


        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: login: Логин не может быть пустым"));

        verify(authService, never()).login(any(), any());
    }

    @Test
    void loginReturnBadRequestWhenBodyWithoutPassword() throws Exception {

        Map<String, String> validHeaders = Map.of(
                HttpHeaders.USER_AGENT, "Mozilla/5.0",
                CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                CustomHttpHeaders.X_DEVICE_ID, UUID.randomUUID().toString()
        );
        String bodyWithoutPassword = """
                {
                    "login": "user"
                }
                """;


        ResultActions resultActions = mockMvc
                .perform(createPostRequest(URL_LOGIN, validHeaders, bodyWithoutPassword))
                .andDo(print());


        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ошибка валидации: password: Пароль не может быть пустым"));

        verify(authService, never()).login(any(), any());
    }

    @Test
    void loginReturnBadRequestWhenHeaderUserAgentMissed() throws Exception {

        Map<String, String> invalidHeaders = Map.of(
                CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1",
                CustomHttpHeaders.X_DEVICE_ID, UUID.randomUUID().toString()
        );
        String body = "{ \"login\": \"user\", \"password\": \"password\" }";

        ResultActions resultActions = mockMvc
                .perform(createPostRequest(URL_LOGIN, invalidHeaders, body))
                .andDo(print());

        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Заголовок '" + HttpHeaders.USER_AGENT + "' пропущен или пуст"));

        verify(authService, never()).login(any(), any());
    }

    @Test
    void loginReturnBadRequestWhenHeaderXAccountIPMissed() throws Exception {

        Map<String, String> invalidHeaders = Map.of(
                HttpHeaders.USER_AGENT, "Mozilla/5.0",
                CustomHttpHeaders.X_DEVICE_ID, UUID.randomUUID().toString()
        );
        String body = "{ \"login\": \"user\", \"password\": \"password\" }";

        ResultActions resultActions = mockMvc
                .perform(createPostRequest(URL_LOGIN, invalidHeaders, body))
                .andDo(print());

        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Заголовок '" + CustomHttpHeaders.X_ACCOUNT_IP + "' пропущен " +
                        "или пуст"));

        verify(authService, never()).login(any(), any());
    }

    @Test
    void loginReturnBadRequestWhenHeaderXDeviceIDMissed() throws Exception {

        Map<String, String> invalidHeaders = Map.of(
                HttpHeaders.USER_AGENT, "Mozilla/5.0",
                CustomHttpHeaders.X_ACCOUNT_IP, "127.0.0.1"
        );
        String body = "{ \"login\": \"user\", \"password\": \"password\" }";

        ResultActions resultActions = mockMvc
                .perform(createPostRequest(URL_LOGIN, invalidHeaders, body))
                .andDo(print());

        resultActions
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Заголовок '" + CustomHttpHeaders.X_DEVICE_ID + "' пропущен " +
                        "или пуст"));

        verify(authService, never()).login(any(), any());
    }

    @Test
    void logoutReturnOkWhenValidRequest() throws Exception {

        SecurityContext securityContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(getJwtAuthenticationAsAdmin());

        ResultActions resultActions = mockMvc.perform(createPostRequest(URL_LOGOUT, null, null)).andDo(print());

        resultActions.andExpect(status().isOk());

        verify(authService, times(1)).logout(any());
    }

    private MockHttpServletRequestBuilder createPostRequest(String url, Map<String, String> headers, String body) {
        MockHttpServletRequestBuilder requestBuilder = post(url)
                .contentType(MediaType.APPLICATION_JSON);

        if (headers != null && !headers.isEmpty()) {
            headers.forEach(requestBuilder::header);
        }

        if (body != null) {
            requestBuilder.content(body);
        }

        return requestBuilder;
    }

    private static Authentication getJwtAuthenticationAsAdmin() {
        String employeeId = "11111111-1111-1111-1111-111111111111";
        String jwtId = "22222222-2222-2222-2222-222222222222";
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));

        return new JwtAuthentication(jwtId, employeeId, authorities);
    }

    @Test
    @DisplayName("Успешное изменение роли")
    void changeRole_Return_200() throws Exception {
        String body = "{ \"role\": \"ADMIN\" }";

        mockMvc.perform(patch(URL_ROLE_CHANGE)
                        .content(body).contentType(MediaType.APPLICATION_JSON))
                .andDo(print()).andExpect(status().isOk());

    }

    @Test
    @DisplayName("Изменение роли с ошибкой")
    void changeRole_Return_400() throws Exception {
        String body = "invalidBody";

        mockMvc.perform(patch(URL_ROLE_CHANGE)
                        .content(body).contentType(MediaType.APPLICATION_JSON))
                .andDo(print()).andExpect(status().isBadRequest());

    }

}

