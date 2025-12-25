package aston.lab.authorizationserver.factory;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.dto.response.AuthResponseDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.provider.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AuthResponseFactory {

    private final JwtTokenProvider jwtTokenProvider;

    public AuthResponseWithTokens generateAuthResponse(Account account, UUID jti) {
        final String JWTId = jti.toString();
        final UUID subject = account.getEmployee().getId();
        final String role = account.getAccountRoles().stream()
                .map(accountRole -> accountRole.getRole().getName())
                .collect(Collectors.joining(", "));

        final String accessToken = jwtTokenProvider.generateAccessToken(JWTId, subject.toString(), role);
        final String refreshToken = jwtTokenProvider.generateRefreshToken(JWTId, subject.toString());
        final long exp = jwtTokenProvider.getAccessTokenExpiration(accessToken);

        String expires = java.time.Instant.ofEpochMilli(exp)
                .atZone(java.time.ZoneId.of("UTC"))
                .format(java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss 'UTC'"));

        AuthResponseDto authResponseDto = AuthResponseDto.builder()
                .expires(expires)
                .employeeId(account.getEmployee().getId())
                .role(role)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();

        return AuthResponseWithTokens.builder()
                .authResponseDto(authResponseDto)
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

}
