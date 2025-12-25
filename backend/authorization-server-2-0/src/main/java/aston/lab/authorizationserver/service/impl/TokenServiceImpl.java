package aston.lab.authorizationserver.service.impl;

import aston.lab.authorizationserver.data.model.Account;
import aston.lab.authorizationserver.data.repository.AccountRepository;
import aston.lab.authorizationserver.dto.request.RefreshTokenRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateTokenRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.TokenValidationResponse;
import aston.lab.authorizationserver.exception.TokenRevokedException;
import aston.lab.authorizationserver.factory.AuthResponseFactory;
import aston.lab.authorizationserver.provider.JwtTokenProvider;
import aston.lab.authorizationserver.service.RevokedTokenService;
import aston.lab.authorizationserver.service.TokenService;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TokenServiceImpl implements TokenService {

    private final AuthResponseFactory authResponseFactory;
    private final JwtTokenProvider jwtTokenProvider;
    private final RevokedTokenService revokedTokenService;
    private final AccountRepository accountRepository;

    @Override
    public TokenValidationResponse validateToken(ValidateTokenRequestDto validateTokenRequestDto) {
        DecodedJWT decodedJWT = jwtTokenProvider.validateAccessToken(validateTokenRequestDto.getAccessToken());
        UUID JWTId = UUID.fromString(decodedJWT.getId());

        if (revokedTokenService.isRevoked(JWTId)) {
            throw new TokenRevokedException();
        }

        String accountId = decodedJWT.getSubject();
        String role = decodedJWT.getClaim("role").asString();
        List<String> roles = Collections.singletonList(role);

        return new TokenValidationResponse(accountId, roles);
    }

    @Override
    public AuthResponseWithTokens refreshToken(RefreshTokenRequestDto refreshTokenDto) {
        DecodedJWT decodedJWT = jwtTokenProvider.validateRefreshToken(refreshTokenDto.getRefreshToken());
        UUID JWTId = UUID.fromString(decodedJWT.getId());

        if (revokedTokenService.isRevoked(JWTId)) {
            throw new TokenRevokedException();
        }

        revokedTokenService.revokeToken(JWTId);

        UUID employeeId = UUID.fromString(decodedJWT.getSubject());

        Account account = accountRepository.findByEmployeeId(employeeId).orElseThrow(() ->
                new EntityNotFoundException("Аккаунт для данного сотрудника не найден"));

        UUID newJti = UUID.randomUUID();

        return authResponseFactory.generateAuthResponse(account, newJti);
    }

}
