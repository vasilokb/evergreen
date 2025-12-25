package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.dto.request.RefreshTokenRequestDto;
import aston.lab.authorizationserver.dto.request.ValidateTokenRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.TokenValidationResponse;

public interface TokenService {

    TokenValidationResponse validateToken(ValidateTokenRequestDto validateTokenRequestDto);

    AuthResponseWithTokens refreshToken(RefreshTokenRequestDto refreshTokenDto);

}
