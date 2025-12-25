package aston.lab.gatewayserver.controller.authorization.Impl;

import aston.lab.gatewayserver.controller.authorization.AuthorizationRoleGatewayController;
import aston.lab.gatewayserver.dto.response.GatewayResponseDTO;
import aston.lab.gatewayserver.service.authorization.AuthorizationRoleGatewayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1.0/role")
@RequiredArgsConstructor
public class AuthorizationRoleGatewayControllerImpl implements AuthorizationRoleGatewayController {

    private final AuthorizationRoleGatewayService authorizationRoleGatewayService;

    @Override
    @GetMapping()
    public ResponseEntity<GatewayResponseDTO> getAllRoles() {

        return authorizationRoleGatewayService.getAllRoles();
    }

}
