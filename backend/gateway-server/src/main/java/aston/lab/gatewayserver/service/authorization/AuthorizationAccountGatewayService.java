package aston.lab.gatewayserver.service.authorization;

import aston.lab.gatewayserver.config.feign.authorization.AuthorizationClient;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.util.JsonDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthorizationAccountGatewayService {

    private final AuthorizationClient authorizationClient;

    public ResponseEntity<GatewayResponseDTO> getAllStatuses(String authorizationToken) {

        return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient.getAllStatuses(authorizationToken).getBody()));
    }

}
