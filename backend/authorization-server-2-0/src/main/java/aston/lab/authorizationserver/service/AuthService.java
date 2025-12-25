package aston.lab.authorizationserver.service;

import aston.lab.authorizationserver.dto.request.LoginRequestDto;
import aston.lab.authorizationserver.dto.response.AuthResponseWithTokens;
import aston.lab.authorizationserver.dto.response.LogoutResponseDto;
import java.util.Map;
import java.util.UUID;

public interface AuthService {

    AuthResponseWithTokens login(LoginRequestDto loginRequestDto, Map<String, String> headers);

    LogoutResponseDto logout(UUID jti);

}

