package aston.lab.clientserver.filter;

import aston.lab.clientserver.dto.request.TokenValidationRequestDto;
import aston.lab.clientserver.exception.InvalidTokenException;
import aston.lab.clientserver.exception.response.ErrorResponse;
import aston.lab.clientserver.security.UserPrincipal;
import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String BEARER_PREFIX = "Bearer ";

    @Value("${auth.token-validation-url}")
    private String tokenValidationUrl;

    @Value("${auth.jwt-filter.disabled}")
    private boolean disabled;

    private final CloseableHttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    protected void doFilterInternal(
            @NotNull HttpServletRequest request,
            @NotNull HttpServletResponse response,
            @NotNull FilterChain filterChain
    ) throws ServletException, IOException {

        if (disabled) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = getTokenFromRequest(request);
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            validate(token);
            DecodedJWT decoded = JWT.decode(token);
            Authentication authentication = getAuthenticationByDecodedJwt(decoded);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception ex) {
            log.error(ex.getMessage());
            SecurityContextHolder.clearContext();
            handlerExceptionResolver.resolveException(request, response, null, ex);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void validate(String token) throws IOException {
        log.info("Validating token on {}", tokenValidationUrl);
        byte[] payload = objectMapper.writeValueAsBytes(new TokenValidationRequestDto(token));
        ClassicHttpRequest authRequest = ClassicRequestBuilder.post(tokenValidationUrl)
                .setEntity(payload, ContentType.APPLICATION_JSON)
                .build();
        httpClient.execute(authRequest, httpResponse -> {
            if (httpResponse.getCode() == 200) {
                return null;
            }

            try (InputStream inputStream = httpResponse.getEntity().getContent()) {
                var errorResponse = objectMapper.readValue(inputStream, ErrorResponse.class);
                throw new InvalidTokenException(errorResponse.getMessage());
            }
        });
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

    private Authentication getAuthenticationByDecodedJwt(DecodedJWT decodedJWT) {
        String employeeId = decodedJWT.getSubject();
        String roles = decodedJWT.getClaim("role").asString();
        Set<SimpleGrantedAuthority> authorities = Arrays.stream(roles.split(","))
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.trim()))
                .collect(Collectors.toSet());

        UserPrincipal user = new UserPrincipal(null, UUID.fromString(employeeId), authorities);

        return new UsernamePasswordAuthenticationToken(user, null, authorities);
    }

}