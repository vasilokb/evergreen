package aston.lab.gatewayserver.service.authorization;

import aston.lab.gatewayserver.config.feign.authorization.AuthorizationClient;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.util.JsonDtoMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationTokenGatewayService {

    private final AuthorizationClient authorizationClient;

    public ResponseEntity<GatewayResponseDTO> validateToken(JsonNode validateTokenRequestJson) {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .validateToken(validateTokenRequestJson).getBody()));
    }

    public ResponseEntity<GatewayResponseDTO> refreshToken(JsonNode refreshTokenJson) {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .refreshToken(refreshTokenJson).getBody()));
    }

}
