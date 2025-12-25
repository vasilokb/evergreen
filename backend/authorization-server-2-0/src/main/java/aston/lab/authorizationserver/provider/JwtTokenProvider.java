package aston.lab.authorizationserver.provider;

import aston.lab.authorizationserver.config.JwtProperties;
import aston.lab.authorizationserver.exception.TokenInvalidException;
import aston.lab.authorizationserver.provider.constant.TokenFields;
import aston.lab.authorizationserver.provider.constant.TokenType;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    private final JwtProperties jwtConfig;

    public String generateAccessToken(String JWTId, String subject, String scope) {
        return generateToken(JWTId, subject, TokenType.ACCESS, jwtConfig.getAccessTokenExpiration(),
                Map.of(TokenFields.FIELD_ROLE, scope));
    }

    public String generateRefreshToken(String JWTId, String subject) {
        return generateToken(JWTId, subject, TokenType.REFRESH, jwtConfig.getRefreshTokenExpiration(), null);
    }

    public DecodedJWT validateAccessToken(String token) {
        return validateToken(token, TokenType.ACCESS);
    }

    public DecodedJWT validateRefreshToken(String token) {
        return validateToken(token, TokenType.REFRESH);
    }

    public long getAccessTokenExpiration(String token) {
        return getTokenExpiration(validateAccessToken(token));
    }

    public long getRefreshTokenExpiration(String token) {
        return getTokenExpiration(validateRefreshToken(token));
    }

    private Algorithm getAlgorithm() {
        return Algorithm.HMAC256(jwtConfig.getSecret());
    }

    private String generateToken(String jwtId, String subject, TokenType tokenType,
                                 long expirationSeconds, Map<String, String> additionalClaims) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plusSeconds(expirationSeconds);

        JWTCreator.Builder tokenBuilder = JWT.create()
                .withJWTId(jwtId)
                .withSubject(subject)
                .withIssuedAt(Date.from(issuedAt))
                .withExpiresAt(Date.from(expiresAt))
                .withClaim(TokenFields.FIELD_TYPE, tokenType.name());

        if (additionalClaims != null) {
            additionalClaims.forEach(tokenBuilder::withClaim);
        }

        return tokenBuilder.sign(getAlgorithm());
    }

    private DecodedJWT validateToken(String token, TokenType tokenType) {
        JWTVerifier verifier = JWT
                .require(getAlgorithm())
                .withClaim(TokenFields.FIELD_TYPE, tokenType.name())
                .build();

        try {
            return verifier.verify(token);
        } catch (TokenExpiredException exception) {
            throw exception;
        } catch (JWTVerificationException exception) {
            throw new TokenInvalidException();
        }
    }

    private long getTokenExpiration(DecodedJWT jwt) {
        return jwt.getExpiresAt().getTime();
    }

}

