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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizationProfileGatewayService {

    private final AuthorizationClient authorizationClient;

    public ResponseEntity<GatewayResponseDTO> getEmployeeProfile(UUID id) {

       return ResponseEntity.ok(JsonDtoMapper
                .toGatewayResponseDTO(authorizationClient
                        .getEmployeeProfile(id).getBody()));
    }

    public ResponseEntity<Void> changePassword(JsonNode changeEmployeePasswordRequestJson) {
        authorizationClient.changePassword(changeEmployeePasswordRequestJson);

        return ResponseEntity.ok().build();
    }

    public ResponseEntity<Void> sendRequestForUpdate(UUID id, JsonNode updateEmployeeDataJson) {
        authorizationClient.sendRequestForUpdate(id, updateEmployeeDataJson);

        return ResponseEntity.ok().build();
    }

}
