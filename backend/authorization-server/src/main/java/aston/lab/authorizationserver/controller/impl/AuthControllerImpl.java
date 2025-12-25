package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.annotation.RequestHeaders;
import aston.lab.authorizationserver.constant.CustomHttpHeaders;
import aston.lab.authorizationserver.controller.AuthController;
import aston.lab.authorizationserver.dto.request.LoginRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.LogoutResponseDto;
import aston.lab.authorizationserver.facade.AuthenticationFacade;
import aston.lab.authorizationserver.service.AuthService;
import aston.lab.authorizationserver.util.CookieUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.util.Map;

@RestController
@RequestMapping("/v1.0")
@RequiredArgsConstructor
@Slf4j
public class AuthControllerImpl implements AuthController {

    private final AuthService authService;
    private final CookieUtil cookieUtil;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(
            @RequestHeaders({
                    @RequestHeader(name = CustomHttpHeaders.X_ACCOUNT_IP),
                    @RequestHeader(name = CustomHttpHeaders.X_DEVICE_ID),
                    @RequestHeader(name = HttpHeaders.USER_AGENT)
            }) Map<String, String> headers,
            @Valid @RequestBody LoginRequestDto loginRequestDto
    ) {

        AuthResponseWithTokens responseWithTokens = authService.login(loginRequestDto, headers);
        AuthResponseDto authResponseDto = responseWithTokens.getAuthResponseDto();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletResponse response = attributes.getResponse();
        cookieUtil.addAuthCookies(response, responseWithTokens.getAccessToken(), responseWithTokens.getRefreshToken());

        return ResponseEntity.ok(authResponseDto);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/logout")
    public ResponseEntity<LogoutResponseDto> logout(AuthenticationFacade authentication) {
        LogoutResponseDto response = authService.logout(authentication.getJWTId());
        return ResponseEntity.ok(response);
    }

}
