package aston.lab.gatewayserver.service;

import aston.lab.gatewayserver.config.feign.authorization.AuthorizationClient;
import aston.lab.gatewayserver.dto.RefreshTokenRequestDto;
import aston.lab.gatewayserver.dto.ValidateTokenRequestDto;
import aston.lab.gatewayserver.util.JsonDtoMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizedUserFilterService {

    private final AuthorizationClient authorizationClient;


    public boolean validateAccessToken(String accessToken) {
        ResponseEntity<JsonNode> response =
                authorizationClient.validateToken(JsonDtoMapper.toGatewayJsonNode(new ValidateTokenRequestDto(accessToken)));

        return response.getStatusCode().is2xxSuccessful();
    }

    public String validateRefreshToken(String refreshToken) {
        ResponseEntity<JsonNode> response =
                authorizationClient.refreshToken(JsonDtoMapper.toGatewayJsonNode(new RefreshTokenRequestDto(refreshToken)));

        return response.getStatusCode().is2xxSuccessful() ? response.getBody().asText("accessToken") :
                throwAuthException("Пользователь не авторизован!");
    }

    public List<String> getRole(String accessToken) {
        ResponseEntity<JsonNode> response =
                authorizationClient.validateToken(JsonDtoMapper.toGatewayJsonNode(new ValidateTokenRequestDto(accessToken)));

        return JsonDtoMapper.toTokenValidationResponseDto(response.getBody()).roles();
    }

    private static String throwAuthException(String msg) {
        throw new SecurityException(msg);
    }

}
