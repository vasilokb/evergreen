package aston.lab.gatewayserver.service.authorization;

import aston.lab.gatewayserver.config.feign.authorization.AuthorizationClient;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.util.JsonDtoMapper;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationPositionGatewayService {

    private final AuthorizationClient authorizationClient;

    public ResponseEntity<GatewayResponseDTO> getAllPositions() {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .getAllPositions().getBody()));
    }
}
