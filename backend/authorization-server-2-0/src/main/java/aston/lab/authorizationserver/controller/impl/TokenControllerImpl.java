package aston.lab.authorizationserver.controller.impl;

import aston.lab.authorizationserver.controller.TokenController;
import aston.lab.authorizationserver.dto.request.RefreshTokenRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateTokenRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.TokenValidationResponse;
import aston.lab.authorizationserver.service.TokenService;
import aston.lab.authorizationserver.util.CookieUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@RestController
@RequestMapping("/v1.0/token")
@RequiredArgsConstructor
@Slf4j
public class TokenControllerImpl implements TokenController {

    private final TokenService tokenService;
    private final CookieUtil cookieUtil;

    @PostMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validateToken(@Valid @RequestBody ValidateTokenRequestDto validateTokenRequestDto) {
        TokenValidationResponse response = tokenService.validateToken(validateTokenRequestDto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refreshToken(@Valid @RequestBody RefreshTokenRequestDto refreshTokenDto) {
        AuthResponseWithTokens responseWithTokens = tokenService.refreshToken(refreshTokenDto);
        AuthResponseDto authResponseDto = responseWithTokens.getAuthResponseDto();

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletResponse response = attributes.getResponse();
            if (response != null) {
                cookieUtil.addAuthCookies(response, responseWithTokens.getAccessToken(), responseWithTokens.getRefreshToken());
            } else {
                log.warn("HttpServletResponse равен null, не удалось добавить куки в запрос обновления токена");
            }
        } else {
            log.warn("ServletRequestAttributes равен null, не удалось добавить куки в запрос обновления токена");
        }
        return ResponseEntity.ok(authResponseDto);
    }

}
