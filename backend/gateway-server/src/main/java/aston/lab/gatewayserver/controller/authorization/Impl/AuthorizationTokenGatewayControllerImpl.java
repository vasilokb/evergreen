package aston.lab.gatewayserver.controller.authorization.Impl;

import aston.lab.gatewayserver.controller.authorization.AuthorizationTokenGatewayController;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.service.authorization.AuthorizationTokenGatewayService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1.0/token")
@RequiredArgsConstructor
public class AuthorizationTokenGatewayControllerImpl implements AuthorizationTokenGatewayController {

    private final AuthorizationTokenGatewayService authorizationTokenGatewayService;

    @Override
    @PostMapping("/validate")
    public ResponseEntity<GatewayResponseDTO> validateToken(@RequestBody JsonNode validateTokenRequestJson) {

        return authorizationTokenGatewayService.validateToken(validateTokenRequestJson);
    }

    @Override
    @PostMapping("/refresh")
    public ResponseEntity<GatewayResponseDTO> refreshToken(@RequestBody JsonNode refreshTokenJson) {

        return authorizationTokenGatewayService.refreshToken(refreshTokenJson);
    }

}
