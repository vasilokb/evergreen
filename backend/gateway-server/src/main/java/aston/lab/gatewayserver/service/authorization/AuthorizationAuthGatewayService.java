package aston.lab.gatewayserver.service.authorization;

import aston.lab.gatewayserver.config.feign.authorization.AuthorizationClient;
import aston.lab.gatewayserver.dto.request.authorization.LoginRequestDto;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.dto.response.authorization.AuthResponseDto;
import aston.lab.gatewayserver.util.CookiesHeaderMapper;
import aston.lab.gatewayserver.util.JsonDtoMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthorizationAuthGatewayService {

    private final AuthorizationClient authorizationClient;

    private final ObjectMapper objectMapper;


    public ResponseEntity<GatewayResponseDTO> login(String accountIp, String deviceId, String userAgent,
                                                    LoginRequestDto loginRequestDto) throws JsonProcessingException {

        ResponseEntity<JsonNode> authServiceResponse = authorizationClient.login(
                accountIp,
                deviceId,
                userAgent,
                loginRequestDto
        );

        JsonDtoMapper.toGatewayResponseDTO(authServiceResponse.getBody());

        Map<String, String> tokens = CookiesHeaderMapper.extractTokensFromCookies(authServiceResponse.getHeaders());

        AuthResponseDto authResponse = objectMapper.treeToValue(
                authServiceResponse.getBody(),
                AuthResponseDto.class
        );

        AuthResponseDto updatedAuthResponse = new AuthResponseDto(
                Optional.ofNullable(tokens.get("access_token")).orElse(authResponse.accessToken()),
                Optional.ofNullable(tokens.get("refresh_token")).orElse(authResponse.refreshToken()),
                authResponse.expires(),
                authResponse.employeeId(),
                authResponse.role()
        );

        GatewayResponseDTO responseDTO =
                JsonDtoMapper.toGatewayResponseDTO(JsonDtoMapper.toGatewayJsonNode(updatedAuthResponse));

        return ResponseEntity.ok(responseDTO);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(String authorizationToken) {
        authorizationClient.logout(authorizationToken);

        return ResponseEntity.ok().build();
    }

}
