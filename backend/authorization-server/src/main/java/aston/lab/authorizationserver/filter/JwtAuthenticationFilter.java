package aston.lab.authorizationserver.filter;

import aston.lab.authorizationserver.exception.TokenRevokedException;
import aston.lab.authorizationserver.provider.JwtTokenProvider;
import aston.lab.authorizationserver.provider.constant.TokenFields;
import aston.lab.authorizationserver.service.RevokedTokenService;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String BEARER_PREFIX = "Bearer ";

    private final RevokedTokenService revokedTokenService;
    private final JwtTokenProvider jwtTokenProvider;
    private final HandlerExceptionResolver handlerExceptionResolver;
    private final RequestMappingHandlerMapping requestMappingHandlerMapping;

    @Override
    protected void doFilterInternal(
            @NotNull HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull FilterChain filterChain
    ) throws ServletException, IOException {
        HandlerMethod handlerMethod = getHandlerMethod(request);

        if (handlerMethod != null && !handlerMethod.hasMethodAnnotation(PreAuthorize.class)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = getTokenFromRequest(request);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            DecodedJWT decodedJWT = jwtTokenProvider.validateAccessToken(token);

            if (isTokenRevoked(decodedJWT)) {
                throw new TokenRevokedException();
            }

            Authentication authentication = getAuthenticationByDecodedJwt(decodedJWT);
            authentication.setAuthenticated(true);

            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception ex) {
            SecurityContextHolder.clearContext();
            delegateException(request, response, ex);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            return authHeader.substring(BEARER_PREFIX.length()).trim();
        }

        return Optional.ofNullable(request.getCookies())
                .stream()
                .flatMap(Arrays::stream)
                .filter(cookie -> cookie.getName().equals("access_token"))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    private boolean isTokenRevoked(DecodedJWT decodedJWT) {
        UUID jti = UUID.fromString(decodedJWT.getId());
        return revokedTokenService.isRevoked(jti);
    }

    private Authentication getAuthenticationByDecodedJwt(DecodedJWT decodedJWT) {
        String jti = decodedJWT.getId();
        String employeeId = decodedJWT.getSubject();
        String roles = decodedJWT.getClaim(TokenFields.FIELD_ROLE).asString();
        List<GrantedAuthority> authorities = Arrays.stream(roles.split(","))
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.trim()))
                .collect(Collectors.toList());

        return new JwtAuthentication(jti, employeeId, authorities);
    }

    private HandlerMethod getHandlerMethod(HttpServletRequest request) {
        try {
            return (HandlerMethod) Objects.requireNonNull(requestMappingHandlerMapping.getHandler(request)).getHandler();
        } catch (Exception e) {
            return null;
        }
    }

    private void delegateException(HttpServletRequest request, HttpServletResponse response, Exception exception) {
        handlerExceptionResolver.resolveException(request, response, null, exception);
    }

}