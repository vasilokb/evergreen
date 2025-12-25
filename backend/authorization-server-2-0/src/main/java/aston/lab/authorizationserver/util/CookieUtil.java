package aston.lab.authorizationserver.util;

import aston.lab.authorizationserver.config.CookieProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CookieUtil {

    private final CookieProperties cookieProperties;

    public void addAuthCookies(HttpServletResponse response, String accessToken, String refreshToken) {
        Cookie accessCookie = createCookie("access_token", accessToken, cookieProperties.getAccessTokenMaxAge(), "/");
        Cookie refreshCookie = createCookie("refresh_token", refreshToken, cookieProperties.getRefreshTokenMaxAge(), "/auth/v1.0/token/refresh");

        response.addCookie(accessCookie);
        response.addCookie(refreshCookie);
    }

    private Cookie createCookie(String name, String value, int maxAge, String path) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(cookieProperties.isHttpOnly());
        cookie.setSecure(cookieProperties.isSecure());
        cookie.setPath(path);
        cookie.setMaxAge(maxAge);
        cookie.setAttribute("SameSite", cookieProperties.getSameSite());
        return cookie;
    }

}

