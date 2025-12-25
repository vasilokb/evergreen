package aston.lab.gatewayserver.controller.authorization.Impl;

import aston.lab.gatewayserver.controller.authorization.AuthorizationPositionGatewayController;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.service.authorization.AuthorizationPositionGatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1.0/position")
@RequiredArgsConstructor
public class AuthorizationPositionGatewayControllerImpl implements AuthorizationPositionGatewayController {

    private final AuthorizationPositionGatewayService authorizationPositionGatewayService;

    @Override
    @GetMapping()
    public ResponseEntity<GatewayResponseDTO> getAllPositions() {

        return authorizationPositionGatewayService.getAllPositions();
    }

}
